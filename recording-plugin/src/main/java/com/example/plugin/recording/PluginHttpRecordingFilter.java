package com.example.plugin.recording;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.example.plugin.PluginRegistrationService;
import com.example.plugin.upload.RecordingUploadService;
import com.example.rpc.RpcInvocation;
import com.example.rpc.RpcRecordingContext;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 插件版 HTTP 请求录制过滤器
 * 与主应用共用 RpcRecordingContext，实现 HTTP+RPC 录制并存；RPC 子调用一并上报平台。
 */
@Component
@Order(2)
public class PluginHttpRecordingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(PluginHttpRecordingFilter.class);
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final int MAX_BODY_SIZE = 64 * 1024; // 64KB

    private final PluginRecordingProperties properties;
    private final PluginRecordingStorageService storageService;
    private final ObjectMapper objectMapper;
    private final PluginRegistrationService registrationService;
    private final RecordingUploadService uploadService;

    @Autowired
    public PluginHttpRecordingFilter(PluginRecordingProperties properties,
                                   PluginRecordingStorageService storageService,
                                   ObjectMapper objectMapper,
                                   PluginRegistrationService registrationService,
                                   RecordingUploadService uploadService) {
        this.properties = properties;
        this.storageService = storageService;
        this.objectMapper = objectMapper;
        this.registrationService = registrationService;
        this.uploadService = uploadService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!properties.isEnabled() || !(request instanceof HttpServletRequest)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (!shouldRecord(httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        String traceId = getOrCreateTraceId(httpRequest);
        RpcRecordingContext.setTraceId(traceId);
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpRequest, MAX_BODY_SIZE);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);

        try {
            chain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            try {
                PluginRecordingRecord record = buildRecordingRecord(traceId, wrappedRequest, wrappedResponse);
                if (record != null) {
                    List<PluginRpcInvocation> rpcCalls = toPluginRpcInvocations(RpcRecordingContext.getSubInvocations());
                    record.setSubInvocations(rpcCalls);
                    storageService.saveRecording(record);
                    uploadService.uploadAsync(record);
                    log.debug("Plugin recorded request: {} {} - traceId: {}, rpcCalls: {}",
                            record.getRequest().getMethod(), record.getRequest().getUri(), traceId, rpcCalls.size());
                }
            } catch (Exception e) {
                log.warn("Failed to save plugin recording: {}", e.getMessage());
            } finally {
                wrappedResponse.copyBodyToResponse();
            }
        }
    }

    private boolean shouldRecord(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if (!properties.getMethods().contains(method)) {
            return false;
        }

        // 按客户端 IP 过滤
        if (!properties.getAllowedClientIps().isEmpty()) {
            String clientIp = getClientIp(request);
            if (!matchClientIp(clientIp, properties.getAllowedClientIps())) {
                return false;
            }
        }

        // 按服务端端口过滤
        if (!properties.getAllowedPorts().isEmpty()) {
            int localPort = request.getLocalPort();
            if (!properties.getAllowedPorts().contains(localPort)) {
                return false;
            }
        }

        for (String exclude : properties.getExcludePaths()) {
            if (uri.startsWith(exclude)) {
                return false;
            }
        }

        if (properties.getIncludePaths().isEmpty()) {
            return true;
        }

        for (String include : properties.getIncludePaths()) {
            if (uri.startsWith(include)) {
                return true;
            }
        }
        return false;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "";
    }

    private boolean matchClientIp(String clientIp, List<String> allowedPatterns) {
        for (String pattern : allowedPatterns) {
            if (pattern == null || pattern.isEmpty()) continue;
            String p = pattern.trim();
            if (p.equals(clientIp)) return true;
            if (p.endsWith(".*")) {
                String prefix = p.substring(0, p.length() - 2);
                if (clientIp.startsWith(prefix)) return true;
            }
            if (p.equals("*")) return true;
        }
        return false;
    }

    private Map<String, List<String>> parseQueryParams(String queryString) {
        Map<String, List<String>> params = new LinkedHashMap<>();
        if (queryString == null || queryString.isEmpty()) return params;
        try {
            for (String pair : queryString.split("&")) {
                int eq = pair.indexOf('=');
                String key = eq >= 0 ? URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8.name()) : URLDecoder.decode(pair, StandardCharsets.UTF_8.name());
                String value = eq >= 0 && eq < pair.length() - 1 ? URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8.name()) : "";
                params.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        } catch (UnsupportedEncodingException e) {
            log.warn("Failed to parse query string: {}", e.getMessage());
        }
        return params;
    }

    private String getOrCreateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        return traceId;
    }

    /** 将 recording-api 的 RPC 调用列表转为插件 DTO，实现 HTTP+RPC 录制并存 */
    private List<PluginRpcInvocation> toPluginRpcInvocations(List<RpcInvocation> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        List<PluginRpcInvocation> result = new ArrayList<>(list.size());
        for (RpcInvocation inv : list) {
            PluginRpcInvocation p = new PluginRpcInvocation();
            p.setServiceName(inv.getServiceName());
            p.setMethodName(inv.getMethodName());
            p.setParameterTypes(inv.getParameterTypes());
            p.setArguments(inv.getArguments());
            p.setReturnValue(inv.getReturnValue());
            p.setException(inv.getException());
            result.add(p);
        }
        return result;
    }

    private PluginRecordingRecord buildRecordingRecord(String traceId,
                                                      ContentCachingRequestWrapper request,
                                                      ContentCachingResponseWrapper response) {
        PluginRecordingRecord.RecordedRequest recordedRequest = new PluginRecordingRecord.RecordedRequest();
        recordedRequest.setMethod(request.getMethod());
        recordedRequest.setUri(request.getRequestURI());
        recordedRequest.setQueryString(request.getQueryString());
        recordedRequest.setQueryParams(parseQueryParams(request.getQueryString()));
        recordedRequest.setClientIp(getClientIp(request));
        recordedRequest.setServerPort(request.getLocalPort());
        recordedRequest.setHeaders(getHeaders(request));
        recordedRequest.setBody(getRequestBody(request));

        PluginRecordingRecord.RecordedResponse recordedResponse = new PluginRecordingRecord.RecordedResponse();
        recordedResponse.setStatus(response.getStatus());
        recordedResponse.setHeaders(getResponseHeaders(response));
        recordedResponse.setBody(getResponseBody(response));

        PluginRecordingRecord record = new PluginRecordingRecord(traceId, recordedRequest, recordedResponse);
        record.setPluginInstanceId(registrationService.getPluginInstanceId());
        record.setHostInfo(registrationService.getHostInfo());
        
        return record;
    }

    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (!name.equalsIgnoreCase("authorization") && !name.equalsIgnoreCase("cookie")) {
                headers.put(name, request.getHeader(name));
            }
        }
        return headers;
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content == null || content.length == 0) {
            return null;
        }
        int maxSize = properties.getMaxRequestBodySize() * 1024;
        if (content.length > maxSize) {
            return "[Body truncated, size: " + content.length + "]";
        }
        return new String(content, StandardCharsets.UTF_8);
    }

    private Map<String, String> getResponseHeaders(ContentCachingResponseWrapper response) {
        return response.getHeaderNames().stream()
                .collect(Collectors.toMap(name -> name, response::getHeader, (a, b) -> a, LinkedHashMap::new));
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content == null || content.length == 0) {
            return null;
        }
        int maxSize = properties.getMaxResponseBodySize() * 1024;
        if (content.length > maxSize) {
            return "[Body truncated, size: " + content.length + "]";
        }
        String contentType = response.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            return new String(content, StandardCharsets.UTF_8);
        }
        return new String(content, StandardCharsets.UTF_8);
    }
}