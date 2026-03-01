package com.example.management.controller;

import com.example.management.config.PluginInstallProperties;
import com.example.management.entity.PluginInstance;
import com.example.management.service.PluginManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 插件管理控制器
 */
@RestController
@RequestMapping("/api/plugins")
public class PluginController {

    @Autowired
    private PluginManagementService pluginManagementService;

    @Autowired
    private PluginInstallProperties pluginInstallProperties;

    /**
     * 插件注册
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerPlugin(@RequestBody Map<String, Object> registrationData) {
        try {
            String pluginName = (String) registrationData.get("pluginName");
            String pluginInstanceId = (String) registrationData.get("pluginInstanceId");
            String version = (String) registrationData.get("version");
            String managementServerUrl = (String) registrationData.get("managementServerUrl");
            
            @SuppressWarnings("unchecked")
            Map<String, Object> hostInfoMap = (Map<String, Object>) registrationData.get("hostInfo");
            
            PluginInstance.HostInfo hostInfo = new PluginInstance.HostInfo();
            if (hostInfoMap != null) {
                hostInfo.setHostname((String) hostInfoMap.get("hostname"));
                hostInfo.setIpAddress((String) hostInfoMap.get("ipAddress"));
                hostInfo.setOsName((String) hostInfoMap.get("osName"));
                hostInfo.setOsVersion((String) hostInfoMap.get("osVersion"));
            }

            PluginInstance plugin = pluginManagementService.registerPlugin(
                    pluginName, pluginInstanceId, version, hostInfo, managementServerUrl);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("pluginInstanceId", plugin.getPluginInstanceId());
            response.put("message", "Plugin registered successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 插件注销
     */
    @DeleteMapping("/unregister/{pluginInstanceId}")
    public ResponseEntity<Map<String, Object>> unregisterPlugin(@PathVariable String pluginInstanceId) {
        boolean success = pluginManagementService.unregisterPlugin(pluginInstanceId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("pluginInstanceId", pluginInstanceId);
        if (success) {
            response.put("message", "Plugin unregistered successfully");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Plugin not found");
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 插件心跳
     */
    @PostMapping("/heartbeat")
    public ResponseEntity<Map<String, Object>> heartbeat(@RequestBody Map<String, Object> heartbeatData) {
        String pluginInstanceId = (String) heartbeatData.get("pluginInstanceId");
        boolean success = pluginManagementService.updateHeartbeat(pluginInstanceId);
        
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("success", true);
            response.put("message", "Heartbeat updated");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("error", "Plugin not found");
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 生成在指定 IP 机器上安装插件的脚本：从 Git 拉取代码、构建、并在该机器上运行（指定 IP 安装）
     */
    @GetMapping(value = "/install-script", produces = MediaType.TEXT_PLAIN_VALUE + "; charset=UTF-8")
    public ResponseEntity<String> getInstallScript(
            @RequestParam(required = false) String hostIp,
            @RequestParam(required = false) String platformUrl,
            @RequestParam(required = false) String gitUrl) {
        String baseUrl = platformUrl != null && !platformUrl.isEmpty()
                ? platformUrl.replaceAll("/+$", "")
                : getPlatformBaseUrl();
        String repoUrl = gitUrl != null && !gitUrl.isEmpty()
                ? gitUrl.trim()
                : (pluginInstallProperties.getDefaultGitUrl() != null ? pluginInstallProperties.getDefaultGitUrl() : "");
        String cloneDir = pluginInstallProperties.getCloneDir();

        StringBuilder script = new StringBuilder();
        script.append("#!/bin/bash\n");
        script.append("# 指定 IP 安装录制插件：在目标机器上从 Git 拉取代码并构建、运行\n");
        if (hostIp != null && !hostIp.isEmpty()) {
            script.append("# 请在主机 ").append(hostIp).append(" 上执行本脚本（SSH 到该机器后执行）\n");
        }
        script.append("set -e\n\n");

        if (repoUrl.isEmpty()) {
            script.append("# 错误：未配置 Git 仓库地址。请在管理平台填写「插件 Git 仓库地址」或配置 plugin.install.default-git-url\n");
            script.append("echo 'ERROR: git url not configured'\n");
            script.append("exit 1\n");
        } else {
            script.append("# 1. 检查环境\n");
            script.append("command -v git >/dev/null 2>&1 || { echo '请先安装 git'; exit 1; }\n");
            script.append("command -v mvn >/dev/null 2>&1 || { echo '请先安装 Maven (mvn)'; exit 1; }\n");
            script.append("command -v java >/dev/null 2>&1 || { echo '请先安装 Java'; exit 1; }\n\n");

            script.append("# 2. 克隆插件仓库\n");
            script.append("WORK_DIR=\"${RECORDING_PLUGIN_WORKDIR:-$HOME}\"\n");
            script.append("cd \"$WORK_DIR\"\n");
            script.append("if [ -d \"").append(cloneDir).append("\" ]; then\n");
            script.append("  echo '目录 ").append(cloneDir).append(" 已存在，拉取最新代码...'\n");
            script.append("  cd ").append(cloneDir).append(" && git pull && cd \"$WORK_DIR\"\n");
            script.append("else\n");
            script.append("  git clone ").append(repoUrl).append(" ").append(cloneDir).append("\n");
            script.append("  cd ").append(cloneDir).append("\n");
            script.append("fi\n");
            script.append("cd ").append(cloneDir).append("\n\n");

            script.append("# 3. 构建：先 recording-api，再 recording-plugin\n");
            script.append("echo '构建 recording-api...'\n");
            script.append("cd recording-api && mvn -q clean install -DskipTests && cd ..\n");
            script.append("echo '构建 recording-plugin...'\n");
            script.append("cd recording-plugin && mvn -q clean package -DskipTests && cd ..\n\n");

            script.append("# 4. 启动插件并注册到管理平台\n");
            script.append("JAR=$(find recording-plugin/target -name 'recording-plugin-*-exec.jar' | head -1)\n");
            script.append("if [ -z \"$JAR\" ]; then\n");
            script.append("  echo '未找到插件 JAR，请检查构建是否成功'\n");
            script.append("  exit 1\n");
            script.append("fi\n");
            script.append("echo '启动插件，管理平台: ").append(baseUrl).append("'\n");
            script.append("exec java -jar \"$JAR\" \\\n");
            script.append("  --plugin.recording.enabled=true \\\n");
            script.append("  --plugin.recording.management-server-url=").append(baseUrl).append("\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE + "; charset=UTF-8")
                .body(script.toString());
    }

    private String getPlatformBaseUrl() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                if (req != null) {
                    String scheme = req.getScheme();
                    String server = req.getServerName();
                    int port = req.getServerPort();
                    String path = req.getContextPath();
                    if (("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443)) {
                        return scheme + "://" + server + (path != null ? path : "");
                    }
                    return scheme + "://" + server + ":" + port + (path != null ? path : "");
                }
            }
        } catch (Exception ignored) { }
        return "http://localhost:8081";
    }

    /**
     * 按主机 IP 批量卸载插件（指定 IP 卸载）
     */
    @DeleteMapping("/by-host/{hostIp}")
    public ResponseEntity<Map<String, Object>> unregisterPluginsByHost(@PathVariable String hostIp) {
        List<String> removed = pluginManagementService.unregisterPluginsByHostIp(hostIp);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("unregisteredCount", removed.size());
        response.put("unregisteredIds", removed);
        response.put("message", "已从平台卸载该 IP 上的 " + removed.size() + " 个插件");
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有插件（可按主机 IP 筛选，用于「选择哪台机器已安装插件」）
     */
    @GetMapping
    public ResponseEntity<List<PluginInstance>> getAllPlugins(
            @RequestParam(required = false) String hostIp) {
        List<PluginInstance> plugins = pluginManagementService.getAllPlugins();
        if (hostIp != null && !hostIp.isEmpty()) {
            plugins = plugins.stream()
                    .filter(p -> p.getHostInfo() != null && hostIp.equals(p.getHostInfo().getIpAddress()))
                    .collect(Collectors.toList());
        }
        return ResponseEntity.ok(plugins);
    }

    /**
     * 根据ID获取插件
     */
    @GetMapping("/{pluginInstanceId}")
    public ResponseEntity<PluginInstance> getPluginById(@PathVariable String pluginInstanceId) {
        PluginInstance plugin = pluginManagementService.getPluginById(pluginInstanceId);
        if (plugin != null) {
            return ResponseEntity.ok(plugin);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取插件统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPluginStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", pluginManagementService.getAllPlugins().size());
        stats.put("active", pluginManagementService.getActivePluginCount());
        stats.put("offline", pluginManagementService.getOfflinePluginCount());
        return ResponseEntity.ok(stats);
    }
}