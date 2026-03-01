package com.example.recording;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 录制回放配置属性
 */
@ConfigurationProperties(prefix = "recording")
public class RecordingProperties {

    /** 是否启用录制 */
    private boolean enabled = false;

    /** 录制文件存储路径 */
    private String recordDir = "./records";

    /** 回放文件存储路径 */
    private String replayDir = "./replays";

    /** 最大请求体大小(KB) */
    private int maxRequestBodySize = 1024;

    /** 最大响应体大小(KB) */
    private int maxResponseBodySize = 1024;

    /** 需要录制的HTTP方法 */
    private List<String> methods = Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH");

    /** 需要录制的URL路径前缀，空表示全部 */
    private List<String> includePaths = Arrays.asList("/api/");

    /** 排除的URL路径 */
    private List<String> excludePaths = Arrays.asList("/api/recording/", "/api/replay/", "/actuator/");

    /** 是否录制 RPC 子调用 */
    private boolean rpcRecordingEnabled = true;

    /** 允许录制的客户端IP列表，空表示录制所有IP。支持通配符如 192.168.* */
    private List<String> allowedClientIps = new ArrayList<>();

    /** 允许录制的服务端端口列表，空表示录制所有端口 */
    private List<Integer> allowedPorts = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRecordDir() {
        return recordDir;
    }

    public void setRecordDir(String recordDir) {
        this.recordDir = recordDir;
    }

    public String getReplayDir() {
        return replayDir;
    }

    public void setReplayDir(String replayDir) {
        this.replayDir = replayDir;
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

    public boolean isRpcRecordingEnabled() {
        return rpcRecordingEnabled;
    }

    public void setRpcRecordingEnabled(boolean rpcRecordingEnabled) {
        this.rpcRecordingEnabled = rpcRecordingEnabled;
    }
}
