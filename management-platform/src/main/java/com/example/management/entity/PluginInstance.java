package com.example.management.entity;

import java.time.LocalDateTime;

/**
 * 插件实例实体
 */
public class PluginInstance {
    private String pluginInstanceId;
    private String pluginName;
    private String version;
    private HostInfo hostInfo;
    private String status; // ACTIVE, INACTIVE, OFFLINE
    private LocalDateTime lastHeartbeat;
    private LocalDateTime registeredTime;
    private String managementServerUrl;

    // Constructors
    public PluginInstance() {}

    public PluginInstance(String pluginInstanceId, String pluginName, String version, 
                         HostInfo hostInfo, String managementServerUrl) {
        this.pluginInstanceId = pluginInstanceId;
        this.pluginName = pluginName;
        this.version = version;
        this.hostInfo = hostInfo;
        this.managementServerUrl = managementServerUrl;
        this.status = "ACTIVE";
        this.registeredTime = LocalDateTime.now();
        this.lastHeartbeat = LocalDateTime.now();
    }

    // Getters and Setters
    public String getPluginInstanceId() {
        return pluginInstanceId;
    }

    public void setPluginInstanceId(String pluginInstanceId) {
        this.pluginInstanceId = pluginInstanceId;
    }

    public String getPluginName() {
        return pluginName;
    }

    public void setPluginName(String pluginName) {
        this.pluginName = pluginName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public HostInfo getHostInfo() {
        return hostInfo;
    }

    public void setHostInfo(HostInfo hostInfo) {
        this.hostInfo = hostInfo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }

    public LocalDateTime getRegisteredTime() {
        return registeredTime;
    }

    public void setRegisteredTime(LocalDateTime registeredTime) {
        this.registeredTime = registeredTime;
    }

    public String getManagementServerUrl() {
        return managementServerUrl;
    }

    public void setManagementServerUrl(String managementServerUrl) {
        this.managementServerUrl = managementServerUrl;
    }

    /**
     * 主机信息内部类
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