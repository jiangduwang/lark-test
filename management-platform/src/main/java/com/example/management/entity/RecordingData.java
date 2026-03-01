package com.example.management.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 录制数据实体
 */
public class RecordingData {
    private String id;
    private String pluginInstanceId;
    private String traceId;
    private LocalDateTime timestamp;
    private RecordedRequest request;
    private RecordedResponse response;
    private List<RpcInvocation> subInvocations;
    private HostInfo hostInfo;
    private LocalDateTime receivedTime;

    // Constructors
    public RecordingData() {
        this.id = java.util.UUID.randomUUID().toString();
        this.receivedTime = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPluginInstanceId() {
        return pluginInstanceId;
    }

    public void setPluginInstanceId(String pluginInstanceId) {
        this.pluginInstanceId = pluginInstanceId;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public RecordedRequest getRequest() {
        return request;
    }

    public void setRequest(RecordedRequest request) {
        this.request = request;
    }

    public RecordedResponse getResponse() {
        return response;
    }

    public void setResponse(RecordedResponse response) {
        this.response = response;
    }

    public List<RpcInvocation> getSubInvocations() {
        return subInvocations;
    }

    public void setSubInvocations(List<RpcInvocation> subInvocations) {
        this.subInvocations = subInvocations;
    }

    public HostInfo getHostInfo() {
        return hostInfo;
    }

    public void setHostInfo(HostInfo hostInfo) {
        this.hostInfo = hostInfo;
    }

    public LocalDateTime getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(LocalDateTime receivedTime) {
        this.receivedTime = receivedTime;
    }

    /**
     * 录制的请求信息
     */
    public static class RecordedRequest {
        private String method;
        private String uri;
        private String queryString;
        private Map<String, List<String>> queryParams;
        private Map<String, String> headers;
        private String body;
        private String clientIp;
        private Integer serverPort;

        // Getters and Setters
        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getUri() {
            return uri;
        }

        public void setUri(String uri) {
            this.uri = uri;
        }

        public String getQueryString() {
            return queryString;
        }

        public void setQueryString(String queryString) {
            this.queryString = queryString;
        }

        public Map<String, List<String>> getQueryParams() {
            return queryParams;
        }

        public void setQueryParams(Map<String, List<String>> queryParams) {
            this.queryParams = queryParams;
        }

        public String getClientIp() {
            return clientIp;
        }

        public void setClientIp(String clientIp) {
            this.clientIp = clientIp;
        }

        public Integer getServerPort() {
            return serverPort;
        }

        public void setServerPort(Integer serverPort) {
            this.serverPort = serverPort;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public void setHeaders(Map<String, String> headers) {
            this.headers = headers;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String body) {
            this.body = body;
        }
    }

    /**
     * 录制的响应信息
     */
    public static class RecordedResponse {
        private int status;
        private Map<String, String> headers;
        private String body;

        // Getters and Setters
        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public void setHeaders(Map<String, String> headers) {
            this.headers = headers;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String body) {
            this.body = body;
        }
    }

    /**
     * RPC调用信息
     */
    public static class RpcInvocation {
        private String serviceName;
        private String methodName;
        private List<String> parameterTypes;
        private List<Object> arguments;
        private Object returnValue;
        private String exception;

        // Getters and Setters
        public String getServiceName() {
            return serviceName;
        }

        public void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }

        public String getMethodName() {
            return methodName;
        }

        public void setMethodName(String methodName) {
            this.methodName = methodName;
        }

        public List<String> getParameterTypes() {
            return parameterTypes;
        }

        public void setParameterTypes(List<String> parameterTypes) {
            this.parameterTypes = parameterTypes;
        }

        public List<Object> getArguments() {
            return arguments;
        }

        public void setArguments(List<Object> arguments) {
            this.arguments = arguments;
        }

        public Object getReturnValue() {
            return returnValue;
        }

        public void setReturnValue(Object returnValue) {
            this.returnValue = returnValue;
        }

        public String getException() {
            return exception;
        }

        public void setException(String exception) {
            this.exception = exception;
        }

        public String getIdentity() {
            return serviceName + "#" + methodName;
        }
    }

    /**
     * 主机信息
     */
    public static class HostInfo {
        private String hostname;
        private String ipAddress;
        private String osName;
        private String osVersion;

        public HostInfo() {}

        public HostInfo(String hostname, String ipAddress, String osName, String osVersion) {
            this.hostname = hostname;
            this.ipAddress = ipAddress;
            this.osName = osName;
            this.osVersion = osVersion;
        }

        // Getters and Setters
        public String getHostname() {
            return hostname;
        }

        public void setHostname(String hostname) {
            this.hostname = hostname;
        }

        public String getIpAddress() {
            return ipAddress;
        }

        public void setIpAddress(String ipAddress) {
            this.ipAddress = ipAddress;
        }

        public String getOsName() {
            return osName;
        }

        public void setOsName(String osName) {
            this.osName = osName;
        }

        public String getOsVersion() {
            return osVersion;
        }

        public void setOsVersion(String osVersion) {
            this.osVersion = osVersion;
        }
    }
}