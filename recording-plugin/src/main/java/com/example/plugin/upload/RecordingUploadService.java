package com.example.plugin.upload;

import com.example.plugin.PluginProperties;
import com.example.plugin.recording.PluginRecordingRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 将录制数据（请求入参/出参）上报到管理平台。
 * 核心能力：插件只负责拦截并上报，平台只负责接收与展示。
 */
@Service
public class RecordingUploadService {

    private static final Logger log = LoggerFactory.getLogger(RecordingUploadService.class);
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final PluginProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public RecordingUploadService(PluginProperties properties, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.properties = properties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 异步上报单条录制到平台（请求入参、出参及 RPC 子调用）。
     */
    @Async
    public void uploadAsync(PluginRecordingRecord record) {
        if (record == null || !properties.isEnabled()) return;
        String baseUrl = properties.getManagementServerUrl();
        if (baseUrl == null || baseUrl.isEmpty()) return;

        try {
            Map<String, Object> payload = toUploadPayload(record);
            String url = baseUrl.replaceAll("/+$", "") + "/api/recordings/upload";
            restTemplate.postForObject(url, payload, Map.class);
            log.debug("Uploaded recording to platform: traceId={}", record.getTraceId());
        } catch (Exception e) {
            log.warn("Failed to upload recording to platform: {}", e.getMessage());
        }
    }

    private Map<String, Object> toUploadPayload(PluginRecordingRecord record) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("pluginInstanceId", record.getPluginInstanceId());
        payload.put("traceId", record.getTraceId());
        payload.put("timestamp", toIsoTimestamp(record.getTimestamp()));
        payload.put("request", record.getRequest());
        payload.put("response", record.getResponse());
        payload.put("subInvocations", record.getSubInvocations());
        payload.put("hostInfo", record.getHostInfo());
        return payload;
    }

    private String toIsoTimestamp(long epochMillis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault()).format(ISO_FORMAT);
    }
}
