package com.example.plugin;

import com.example.plugin.recording.PluginRecordingRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PreDestroy;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 插件注册服务
 * 负责向管理平台注册插件实例和上报心跳
 */
@Service
public class PluginRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(PluginRegistrationService.class);
    
    private final PluginProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    private String pluginInstanceId;
    private PluginRecordingRecord.HostInfo hostInfo;
    private volatile boolean registered = false;

    @Autowired
    public PluginRegistrationService(PluginProperties properties, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.properties = properties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.pluginInstanceId = UUID.randomUUID().toString();
        this.hostInfo = collectHostInfo();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (properties.isEnabled()) {
            registerWithManagementServer();
        }
    }

    @PreDestroy
    public void onDestroy() {
        if (registered) {
            unregisterFromManagementServer();
        }
    }

    @Scheduled(fixedRateString = "${plugin.recording.heartbeat-interval:30}000")
    public void sendHeartbeat() {
        if (registered && properties.isEnabled()) {
            sendHeartbeatToManagementServer();
        }
    }

    private void registerWithManagementServer() {
        try {
            Map<String, Object> registrationData = new HashMap<>();
            registrationData.put("pluginName", properties.getPluginName());
            registrationData.put("pluginInstanceId", pluginInstanceId);
            registrationData.put("version", properties.getVersion());
            registrationData.put("hostInfo", hostInfo);
            registrationData.put("status", "ACTIVE");
            
            String url = properties.getManagementServerUrl() + "/api/plugins/register";
            restTemplate.postForObject(url, registrationData, String.class);
            
            registered = true;
            log.info("Plugin registered with management server: {}", properties.getManagementServerUrl());
        } catch (Exception e) {
            log.error("Failed to register plugin with management server: {}", e.getMessage());
        }
    }

    private void unregisterFromManagementServer() {
        try {
            String url = properties.getManagementServerUrl() + "/api/plugins/unregister/" + pluginInstanceId;
            restTemplate.delete(url);
            log.info("Plugin unregistered from management server");
        } catch (Exception e) {
            log.error("Failed to unregister plugin: {}", e.getMessage());
        }
    }

    private void sendHeartbeatToManagementServer() {
        try {
            Map<String, Object> heartbeatData = new HashMap<>();
            heartbeatData.put("pluginInstanceId", pluginInstanceId);
            heartbeatData.put("status", "ACTIVE");
            heartbeatData.put("timestamp", System.currentTimeMillis());
            
            String url = properties.getManagementServerUrl() + "/api/plugins/heartbeat";
            restTemplate.postForObject(url, heartbeatData, String.class);
        } catch (Exception e) {
            log.warn("Failed to send heartbeat: {}", e.getMessage());
        }
    }

    private PluginRecordingRecord.HostInfo collectHostInfo() {
        try {
            InetAddress localhost = InetAddress.getLocalHost();
            return new PluginRecordingRecord.HostInfo(
                    localhost.getHostName(),
                    localhost.getHostAddress(),
                    System.getProperty("os.name"),
                    System.getProperty("os.version")
            );
        } catch (UnknownHostException e) {
            log.warn("Failed to collect host info: {}", e.getMessage());
            return new PluginRecordingRecord.HostInfo("unknown", "unknown", "unknown", "unknown");
        }
    }

    public String getPluginInstanceId() {
        return pluginInstanceId;
    }

    public PluginRecordingRecord.HostInfo getHostInfo() {
        return hostInfo;
    }

    public boolean isRegistered() {
        return registered;
    }
}