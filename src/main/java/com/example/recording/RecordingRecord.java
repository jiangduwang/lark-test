package com.example.recording;

import com.example.rpc.RpcInvocation;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * HTTP 录制记录数据模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RecordingRecord {

    private String traceId;
    private long timestamp;
    private RecordedRequest request;
    private RecordedResponse response;
    /** RPC 子调用列表（回放时 mock） */
    private List<RpcInvocation> subInvocations;

    public RecordingRecord() {
    }

    public RecordingRecord(String traceId, RecordedRequest request, RecordedResponse response) {
        this.traceId = traceId;
        this.timestamp = System.currentTimeMillis();
        this.request = request;
        this.response = response;
    }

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

    public List<RpcInvocation> getSubInvocations() {
        return subInvocations;
    }

    public void setSubInvocations(List<RpcInvocation> subInvocations) {
        this.subInvocations = subInvocations;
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
}
