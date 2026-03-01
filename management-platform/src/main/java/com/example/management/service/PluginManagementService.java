package com.example.management.service;

import com.example.management.entity.PluginInstance;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 插件管理服务
 */
@Service
public class PluginManagementService {

    private final ConcurrentHashMap<String, PluginInstance> pluginInstances = new ConcurrentHashMap<>();

    /**
     * 注册插件
     */
    public PluginInstance registerPlugin(String pluginName, String pluginInstanceId, 
                                       String version, PluginInstance.HostInfo hostInfo,
                                       String managementServerUrl) {
        PluginInstance plugin = new PluginInstance(pluginInstanceId, pluginName, version, hostInfo, managementServerUrl);
        pluginInstances.put(pluginInstanceId, plugin);
        return plugin;
    }

    /**
     * 注销插件
     */
    public boolean unregisterPlugin(String pluginInstanceId) {
        return pluginInstances.remove(pluginInstanceId) != null;
    }

    /**
     * 按主机 IP 批量注销插件（指定 IP 卸载）
     */
    public java.util.List<String> unregisterPluginsByHostIp(String hostIp) {
        if (hostIp == null || hostIp.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        String normalized = hostIp.trim();
        List<String> toRemove = pluginInstances.values().stream()
                .filter(p -> p.getHostInfo() != null && normalized.equals(p.getHostInfo().getIpAddress()))
                .map(PluginInstance::getPluginInstanceId)
                .collect(Collectors.toList());
        toRemove.forEach(pluginInstances::remove);
        return toRemove;
    }

    /**
     * 更新插件心跳
     */
    public boolean updateHeartbeat(String pluginInstanceId) {
        PluginInstance plugin = pluginInstances.get(pluginInstanceId);
        if (plugin != null) {
            plugin.setLastHeartbeat(LocalDateTime.now());
            plugin.setStatus("ACTIVE");
            return true;
        }
        return false;
    }

    /**
     * 获取所有插件
     */
    public List<PluginInstance> getAllPlugins() {
        return pluginInstances.values().stream().collect(Collectors.toList());
    }

    /**
     * 根据ID获取插件
     */
    public PluginInstance getPluginById(String pluginInstanceId) {
        return pluginInstances.get(pluginInstanceId);
    }

    /**
     * 检查并更新离线插件状态
     */
    public void checkOfflinePlugins() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(2); // 2分钟无心跳视为离线
        pluginInstances.values().forEach(plugin -> {
            if (plugin.getLastHeartbeat().isBefore(threshold)) {
                plugin.setStatus("OFFLINE");
            }
        });
    }

    /**
     * 获取活跃插件数量
     */
    public long getActivePluginCount() {
        return pluginInstances.values().stream()
                .filter(p -> "ACTIVE".equals(p.getStatus()))
                .count();
    }

    /**
     * 获取离线插件数量
     */
    public long getOfflinePluginCount() {
        return pluginInstances.values().stream()
                .filter(p -> "OFFLINE".equals(p.getStatus()))
                .count();
    }
}