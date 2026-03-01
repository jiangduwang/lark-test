package com.example.plugin;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 插件配置属性
 */
@ConfigurationProperties(prefix = "plugin.recording")
public class PluginProperties {

    /** 插件是否启用 */
    private boolean enabled = true;

    /** 管理平台地址 */
    private String managementServerUrl = "http://localhost:8081";

    /** 插件注册名称 */
    private String pluginName = "recording-plugin";

    /** 插件版本 */
    private String version = "1.0.0";

    /** 心跳间隔(秒) */
    private int heartbeatInterval = 30;

    /** 最大请求体大小(KB) */
    private int maxRequestBodySize = 1024;

    /** 最大响应体大小(KB) */
    private int maxResponseBodySize = 1024;

    /** 需要录制的HTTP方法 */
    private List<String> methods = Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH");

    /** 需要录制的URL路径前缀，空表示全部 */
    private List<String> includePaths = Arrays.asList("/api/");

    /** 排除的URL路径 */
    private List<String> excludePaths = Arrays.asList("/actuator/");

    /** 是否录制 RPC 子调用 */
    private boolean rpcRecordingEnabled = true;

    /** 允许录制的客户端IP列表 */
    private List<String> allowedClientIps = new ArrayList<>();

    /** 允许录制的服务端端口列表 */
    private List<Integer> allowedPorts = new ArrayList<>();

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getManagementServerUrl() {
        return managementServerUrl;
    }

    public void setManagementServerUrl(String managementServerUrl) {
        this.managementServerUrl = managementServerUrl;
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

    public int getHeartbeatInterval() {
        return heartbeatInterval;
    }

    public void setHeartbeatInterval(int heartbeatInterval) {
        this.heartbeatInterval = heartbeatInterval;
    }

    public int getMaxRequestBodySize() {
        return maxRequestBodySize;
    }

    public void setMaxRequestBodySize(int maxRequestBodySize) {
        this.maxRequestBodySize = maxRequestBodySize;
    }

    public int getMaxResponseBodySize() {
        return maxResponseBodySize;
    }

    public void setMaxResponseBodySize(int maxResponseBodySize) {
        this.maxResponseBodySize = maxResponseBodySize;
    }

    public List<String> getMethods() {
        return methods;
    }

    public void setMethods(List<String> methods) {
        this.methods = methods;
    }

    public List<String> getIncludePaths() {
        return includePaths;
    }

    public void setIncludePaths(List<String> includePaths) {
        this.includePaths = includePaths;
    }

    public List<String> getExcludePaths() {
        return excludePaths;
    }

    public void setExcludePaths(List<String> excludePaths) {
        this.excludePaths = excludePaths;
    }

    public boolean isRpcRecordingEnabled() {
        return rpcRecordingEnabled;
    }

    public void setRpcRecordingEnabled(boolean rpcRecordingEnabled) {
        this.rpcRecordingEnabled = rpcRecordingEnabled;
    }

    public List<String> getAllowedClientIps() {
        return allowedClientIps;
    }

    public void setAllowedClientIps(List<String> allowedClientIps) {
        this.allowedClientIps = allowedClientIps != null ? allowedClientIps : new ArrayList<>();
    }

    public List<Integer> getAllowedPorts() {
        return allowedPorts;
    }

    public void setAllowedPorts(List<Integer> allowedPorts) {
        this.allowedPorts = allowedPorts != null ? allowedPorts : new ArrayList<>();
    }
}