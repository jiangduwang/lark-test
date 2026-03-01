package com.example.recording;

import com.example.rpc.RpcRecordingContext;
import com.example.rpc.RpcInvocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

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
 * HTTP 请求录制过滤器
 * 拦截并录制 HTTP 请求和响应
 */
@Component
@Order(1)
public class HttpRecordingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(HttpRecordingFilter.class);
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final int MAX_BODY_SIZE = 64 * 1024; // 64KB

    private final RecordingProperties properties;
    private final RecordingStorageService storageService;
    private final ObjectMapper objectMapper;

    public HttpRecordingFilter(RecordingProperties properties,
                               RecordingStorageService storageService,
                               ObjectMapper objectMapper) {
        this.properties = properties;
        this.storageService = storageService;
        this.objectMapper = objectMapper;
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

        // 回放请求不录制
        if (httpRequest.getHeader("X-Replay-Mock-Data") != null) {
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
                RecordingRecord record = buildRecordingRecord(traceId, wrappedRequest, wrappedResponse);
                if (record != null) {
                    List<RpcInvocation> subCalls = RpcRecordingContext.getSubInvocations();
                    record.setSubInvocations(subCalls);
                    storageService.saveRecording(record);
                    log.debug("Recorded request: {} {} - traceId: {}, subCalls: {}", record.getRequest().getMethod(),
                            record.getRequest().getUri(), traceId, subCalls.size());
                }
            } catch (Exception e) {
                log.warn("Failed to save recording: {}", e.getMessage());
            } finally {
                RpcRecordingContext.clear();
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

    private RecordingRecord buildRecordingRecord(String traceId,
                                                ContentCachingRequestWrapper request,
                                                ContentCachingResponseWrapper response) {
        RecordingRecord.RecordedRequest recordedRequest = new RecordingRecord.RecordedRequest();
        recordedRequest.setMethod(request.getMethod());
        recordedRequest.setUri(request.getRequestURI());
        recordedRequest.setQueryString(request.getQueryString());
        recordedRequest.setQueryParams(parseQueryParams(request.getQueryString()));
        recordedRequest.setClientIp(getClientIp(request));
        recordedRequest.setServerPort(request.getLocalPort());
        recordedRequest.setHeaders(getHeaders(request));
        recordedRequest.setBody(getRequestBody(request));

        RecordingRecord.RecordedResponse recordedResponse = new RecordingRecord.RecordedResponse();
        recordedResponse.setStatus(response.getStatus());
        recordedResponse.setHeaders(getResponseHeaders(response));
        recordedResponse.setBody(getResponseBody(response));

        return new RecordingRecord(traceId, recordedRequest, recordedResponse);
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
