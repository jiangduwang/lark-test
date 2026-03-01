package com.example.management.service;

import com.example.management.entity.RecordingData;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 录制数据管理服务
 */
@Service
public class RecordingDataService {

    private final List<RecordingData> recordingDataList = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, RecordingData> recordingDataMap = new ConcurrentHashMap<>();

    /**
     * 保存录制数据
     */
    public void saveRecordingData(RecordingData recordingData) {
        recordingDataList.add(0, recordingData); // 添加到开头，最新数据在前
        recordingDataMap.put(recordingData.getId(), recordingData);
        
        // 限制存储数量，防止内存溢出
        if (recordingDataList.size() > 10000) {
            RecordingData oldest = recordingDataList.remove(recordingDataList.size() - 1);
            recordingDataMap.remove(oldest.getId());
        }
    }

    /**
     * 根据ID获取录制数据
     */
    public RecordingData getRecordingDataById(String id) {
        return recordingDataMap.get(id);
    }

    /**
     * 获取所有录制数据
     */
    public List<RecordingData> getAllRecordingData() {
        return recordingDataList;
    }

    /**
     * 根据插件实例ID获取录制数据
     */
    public List<RecordingData> getRecordingDataByPluginInstanceId(String pluginInstanceId) {
        return recordingDataList.stream()
                .filter(data -> pluginInstanceId.equals(data.getPluginInstanceId()))
                .collect(Collectors.toList());
    }

    /**
     * 根据主机IP获取录制数据
     */
    public List<RecordingData> getRecordingDataByHostIp(String hostIp) {
        return recordingDataList.stream()
                .filter(data -> data.getHostInfo() != null && hostIp.equals(data.getHostInfo().getIpAddress()))
                .collect(Collectors.toList());
    }

    /**
     * 获取最近的录制数据
     */
    public List<RecordingData> getRecentRecordingData(int limit) {
        return recordingDataList.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 获取指定时间范围内的录制数据
     */
    public List<RecordingData> getRecordingDataByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return recordingDataList.stream()
                .filter(data -> {
                    LocalDateTime dataTime = data.getTimestamp() != null ? data.getTimestamp() : data.getReceivedTime();
                    return !dataTime.isBefore(startTime) && !dataTime.isAfter(endTime);
                })
                .collect(Collectors.toList());
    }

    /**
     * 删除录制数据
     */
    public boolean deleteRecordingData(String id) {
        RecordingData removed = recordingDataMap.remove(id);
        if (removed != null) {
            recordingDataList.remove(removed);
            return true;
        }
        return false;
    }

    /**
     * 清空所有录制数据
     */
    public void clearAllRecordingData() {
        recordingDataList.clear();
        recordingDataMap.clear();
    }

    /**
     * 获取录制数据统计信息
     */
    public RecordingStats getRecordingStats() {
        RecordingStats stats = new RecordingStats();
        stats.setTotalCount(recordingDataList.size());
        
        // 按插件分组统计
        recordingDataList.stream()
                .collect(Collectors.groupingBy(RecordingData::getPluginInstanceId, Collectors.counting()))
                .forEach((pluginId, count) -> stats.getPluginDataCount().put(pluginId, count.intValue()));
        
        // 按主机分组统计
        recordingDataList.stream()
                .filter(data -> data.getHostInfo() != null)
                .collect(Collectors.groupingBy(data -> data.getHostInfo().getIpAddress(), Collectors.counting()))
                .forEach((hostIp, count) -> stats.getHostDataCount().put(hostIp, count.intValue()));
        
        return stats;
    }

    /**
     * 录制数据统计信息
     */
    public static class RecordingStats {
        private int totalCount;
        private ConcurrentHashMap<String, Integer> pluginDataCount = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, Integer> hostDataCount = new ConcurrentHashMap<>();

        // Getters and Setters
        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public ConcurrentHashMap<String, Integer> getPluginDataCount() {
            return pluginDataCount;
        }

        public void setPluginDataCount(ConcurrentHashMap<String, Integer> pluginDataCount) {
            this.pluginDataCount = pluginDataCount;
        }

        public ConcurrentHashMap<String, Integer> getHostDataCount() {
            return hostDataCount;
        }

        public void setHostDataCount(ConcurrentHashMap<String, Integer> hostDataCount) {
            this.hostDataCount = hostDataCount;
        }
    }
}