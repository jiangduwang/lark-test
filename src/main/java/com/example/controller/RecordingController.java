package com.example.controller;

import com.example.recording.RecordingProperties;
import com.example.recording.RecordingRecord;
import com.example.recording.RecordingStorageService;
import com.example.service.ReplayService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 录制回放 API 控制器
 */
@RestController
@RequestMapping("/api/recording")
public class RecordingController {

    private static final Logger log = LoggerFactory.getLogger(RecordingController.class);

    @Autowired
    private RecordingStorageService storageService;

    @Autowired
    private ReplayService replayService;

    @Autowired
    private RecordingProperties recordingProperties;

    /**
     * 开始录制
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startRecording() {
        recordingProperties.setEnabled(true);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "录制已开始");
        return ResponseEntity.ok(result);
    }

    /**
     * 结束录制
     */
    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stopRecording() {
        recordingProperties.setEnabled(false);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "录制已结束");
        return ResponseEntity.ok(result);
    }

    /**
     * 获取录制状态和过滤配置
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", recordingProperties.isEnabled());
        result.put("allowedClientIps", recordingProperties.getAllowedClientIps());
        result.put("allowedPorts", recordingProperties.getAllowedPorts());
        return ResponseEntity.ok(result);
    }

    /**
     * 更新录制过滤配置（指定 IP、端口）
     */
    @PostMapping("/config")
    public ResponseEntity<Map<String, Object>> updateConfig(
            @RequestBody Map<String, Object> config) {
        if (config.containsKey("allowedClientIps")) {
            Object ips = config.get("allowedClientIps");
            if (ips instanceof List) {
                List<String> list = new java.util.ArrayList<>();
                for (Object o : (List<?>) ips) {
                    if (o != null) list.add(o.toString().trim());
                }
                recordingProperties.setAllowedClientIps(list);
            }
        }
        if (config.containsKey("allowedPorts")) {
            Object ports = config.get("allowedPorts");
            if (ports instanceof List) {
                List<Integer> list = new java.util.ArrayList<>();
                for (Object o : (List<?>) ports) {
                    if (o instanceof Number) list.add(((Number) o).intValue());
                    else if (o != null) {
                        try { list.add(Integer.parseInt(o.toString())); } catch (NumberFormatException ignored) {}
                    }
                }
                recordingProperties.setAllowedPorts(list);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("allowedClientIps", recordingProperties.getAllowedClientIps());
        result.put("allowedPorts", recordingProperties.getAllowedPorts());
        return ResponseEntity.ok(result);
    }

    /**
     * 获取录制文件列表
     */
    @GetMapping("/list")
    public ResponseEntity<List<String>> listRecordings() {
        List<String> recordings = storageService.listRecordings();
        return ResponseEntity.ok(recordings);
    }

    /**
     * 获取录制列表（含完整详情，用于前端展示）
     */
    @GetMapping("/list-details")
    public ResponseEntity<List<Map<String, Object>>> listRecordingsWithDetails() {
        List<String> filenames = storageService.listRecordings();
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (String filename : filenames) {
            try {
                RecordingRecord record = storageService.loadRecording(filename);
                Map<String, Object> item = new HashMap<>();
                item.put("filename", filename);
                item.put("record", record);
                result.add(item);
            } catch (Exception e) {
                log.warn("Failed to load recording {}: {}", filename, e.getMessage());
            }
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 获取单个录制详情
     */
    @GetMapping("/{filename}")
    public ResponseEntity<?> getRecording(@PathVariable String filename) {
        try {
            RecordingRecord record = storageService.loadRecording(filename);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            log.warn("Failed to load recording: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除录制文件
     */
    @DeleteMapping("/{filename}")
    public ResponseEntity<Map<String, Object>> deleteRecording(@PathVariable String filename) {
        boolean deleted = storageService.deleteRecording(filename);
        Map<String, Object> result = new HashMap<>();
        result.put("success", deleted);
        result.put("filename", filename);
        return ResponseEntity.ok(result);
    }

    /**
     * 回放录制的请求
     * @param filename 录制文件名
     * @param targetUrl 可选，目标URL，默认使用当前服务
     */
    @PostMapping("/replay/{filename}")
    public ResponseEntity<Map<String, Object>> replayRecording(
            @PathVariable String filename,
            @RequestParam(required = false) String targetUrl) {
        Map<String, Object> result = replayService.replay(filename, targetUrl);
        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 批量回放
     */
    @PostMapping("/replay-batch")
    public ResponseEntity<Map<String, Object>> replayBatch(
            @RequestParam(required = false) String targetUrl) {
        List<String> recordings = storageService.listRecordings();
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (String filename : recordings) {
            Map<String, Object> replayResult = replayService.replay(filename, targetUrl);
            if (Boolean.TRUE.equals(replayResult.get("success"))) {
                successCount++;
            } else {
                failCount++;
            }
        }

        result.put("total", recordings.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        return ResponseEntity.ok(result);
    }
}
