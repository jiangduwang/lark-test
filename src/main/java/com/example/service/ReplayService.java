package com.example.service;

import com.example.recording.RecordingRecord;
import com.example.recording.RecordingStorageService;
import com.example.rpc.RpcInvocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流量回放服务
 */
@Service
public class ReplayService {

    private static final String REPLAY_MOCK_HEADER = "X-Replay-Mock-Data";

    private static final Logger log = LoggerFactory.getLogger(ReplayService.class);
    private final RecordingStorageService storageService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public ReplayService(RecordingStorageService storageService, ObjectMapper objectMapper) {
        this.storageService = storageService;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> replay(String filename, String targetUrl) {
        Map<String, Object> result = new HashMap<>();

        try {
            RecordingRecord record = storageService.loadRecording(filename);
            RecordingRecord.RecordedRequest request = record.getRequest();
            if (request == null) {
                result.put("success", false);
                result.put("error", "Invalid recording: missing request");
                return result;
            }

            String baseUrl = targetUrl != null && !targetUrl.isEmpty()
                    ? targetUrl.replaceAll("/$", "")
                    : "http://localhost:8080";

            String url = baseUrl + request.getUri();
            if (request.getQueryString() != null && !request.getQueryString().isEmpty()) {
                url += "?" + request.getQueryString();
            }

            HttpHeaders headers = new HttpHeaders();
            if (request.getHeaders() != null) {
                request.getHeaders().forEach(headers::set);
            }
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 回放时携带 RPC mock 数据，mock 所有子调用
            List<RpcInvocation> subInvocations = record.getSubInvocations();
            if (subInvocations != null && !subInvocations.isEmpty()) {
                String mockJson = objectMapper.writeValueAsString(subInvocations);
                String mockBase64 = Base64.getEncoder().encodeToString(mockJson.getBytes(StandardCharsets.UTF_8));
                headers.set(REPLAY_MOCK_HEADER, mockBase64);
                log.debug("Replay with {} RPC mock invocations", subInvocations.size());
            }

            HttpEntity<String> entity = new HttpEntity<>(
                    request.getBody() != null ? request.getBody() : "",
                    headers
            );

            ResponseEntity<String> response;
            switch (request.getMethod().toUpperCase()) {
                case "GET":
                    response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
                    break;
                case "POST":
                    response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
                    break;
                case "PUT":
                    response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
                    break;
                case "DELETE":
                    response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
                    break;
                case "PATCH":
                    response = restTemplate.exchange(url, HttpMethod.PATCH, entity, String.class);
                    break;
                default:
                    result.put("success", false);
                    result.put("error", "Unsupported method: " + request.getMethod());
                    return result;
            }

            result.put("success", true);
            result.put("replayStatus", response.getStatusCodeValue());
            result.put("replayResponse", response.getBody());
            result.put("originalStatus", record.getResponse() != null ? record.getResponse().getStatus() : null);
            result.put("traceId", record.getTraceId());

        } catch (Exception e) {
            log.error("Replay failed for {}: {}", filename, e.getMessage());
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }
}
