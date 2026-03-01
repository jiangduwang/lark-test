package com.example.management.controller;

import com.example.management.entity.RecordingData;
import com.example.management.service.RecordingDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 录制数据控制器
 */
@RestController
@RequestMapping("/api/recordings")
public class RecordingDataController {

    @Autowired
    private RecordingDataService recordingDataService;

    /**
     * 上传录制数据
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadRecordingData(@RequestBody RecordingData recordingData) {
        try {
            recordingDataService.saveRecordingData(recordingData);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("recordingId", recordingData.getId());
            response.put("message", "Recording data uploaded successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取所有录制数据
     */
    @GetMapping
    public ResponseEntity<List<RecordingData>> getAllRecordings(
            @RequestParam(defaultValue = "50") int limit) {
        List<RecordingData> recordings = recordingDataService.getRecentRecordingData(limit);
        return ResponseEntity.ok(recordings);
    }

    /**
     * 根据ID获取录制数据
     */
    @GetMapping("/{id}")
    public ResponseEntity<RecordingData> getRecordingById(@PathVariable String id) {
        RecordingData recording = recordingDataService.getRecordingDataById(id);
        if (recording != null) {
            return ResponseEntity.ok(recording);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 根据插件实例ID获取录制数据
     */
    @GetMapping("/plugin/{pluginInstanceId}")
    public ResponseEntity<List<RecordingData>> getRecordingsByPlugin(
            @PathVariable String pluginInstanceId,
            @RequestParam(defaultValue = "50") int limit) {
        List<RecordingData> recordings = recordingDataService.getRecordingDataByPluginInstanceId(pluginInstanceId);
        // 限制返回数量
        if (recordings.size() > limit) {
            recordings = recordings.subList(0, limit);
        }
        return ResponseEntity.ok(recordings);
    }

    /**
     * 根据主机IP获取录制数据
     */
    @GetMapping("/host/{hostIp}")
    public ResponseEntity<List<RecordingData>> getRecordingsByHost(
            @PathVariable String hostIp,
            @RequestParam(defaultValue = "50") int limit) {
        List<RecordingData> recordings = recordingDataService.getRecordingDataByHostIp(hostIp);
        // 限制返回数量
        if (recordings.size() > limit) {
            recordings = recordings.subList(0, limit);
        }
        return ResponseEntity.ok(recordings);
    }

    /**
     * 获取指定时间范围内的录制数据
     */
    @GetMapping("/range")
    public ResponseEntity<List<RecordingData>> getRecordingsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            
            List<RecordingData> recordings = recordingDataService.getRecordingDataByTimeRange(start, end);
            // 限制返回数量
            if (recordings.size() > limit) {
                recordings = recordings.subList(0, limit);
            }
            return ResponseEntity.ok(recordings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除录制数据
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRecording(@PathVariable String id) {
        boolean success = recordingDataService.deleteRecordingData(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("id", id);
        if (success) {
            response.put("message", "Recording data deleted successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Recording data not found");
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取录制数据统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<RecordingDataService.RecordingStats> getRecordingStats() {
        RecordingDataService.RecordingStats stats = recordingDataService.getRecordingStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * 清空所有录制数据
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearAllRecordings() {
        recordingDataService.clearAllRecordingData();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "All recording data cleared");
        return ResponseEntity.ok(response);
    }
}