package com.example.plugin.recording;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * 插件版HTTP录制记录数据模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PluginRecordingRecord {

    private String traceId;
    private long timestamp;
    private RecordedRequest request;
    private RecordedResponse response;
    /** RPC 子调用列表（回放时 mock） */
    private List<PluginRpcInvocation> subInvocations;
    /** 插件实例标识 */
    private String pluginInstanceId;
    /** 主机信息 */
    private HostInfo hostInfo;

    public PluginRecordingRecord() {
    }

    public PluginRecordingRecord(String traceId, RecordedRequest request, RecordedResponse response) {
        this.traceId = traceId;
        this.timestamp = System.currentTimeMillis();
        this.request = request;
        this.response = response;
    }

    // Getters and Setters
    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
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

    public List<PluginRpcInvocation> getSubInvocations() {
        return subInvocations;
    }

    public void setSubInvocations(List<PluginRpcInvocation> subInvocations) {
        this.subInvocations = subInvocations;
    }

    public String getPluginInstanceId() {
        return pluginInstanceId;
    }

    public void setPluginInstanceId(String pluginInstanceId) {
        this.pluginInstanceId = pluginInstanceId;
    }

    public HostInfo getHostInfo() {
        return hostInfo;
    }

    public void setHostInfo(HostInfo hostInfo) {
        this.hostInfo = hostInfo;
    }

    /**
     * 录制的请求信息
     */
    public static class RecordedRequest {
        private String method;
        private String uri;
        private String queryString;
        /** GET 请求参数，key 为参数名，value 为参数值列表（支持多值） */
        private Map<String, List<String>> queryParams;
        private Map<String, String> headers;
        private String body;
        /** 客户端 IP */
        private String clientIp;
        /** 服务端端口 */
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