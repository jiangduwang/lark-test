package com.example.management.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 指定 IP 安装插件相关配置（从 Git 拉取代码并在目标机器构建安装）
 */
@ConfigurationProperties(prefix = "plugin.install")
public class PluginInstallProperties {

    /** 插件所在 Git 仓库地址（完整项目，含 recording-api、recording-plugin） */
    private String defaultGitUrl = "";

    /** 克隆到目标机器上的目录名 */
    private String cloneDir = "lark-test";

    public String getDefaultGitUrl() {
        return defaultGitUrl;
    }

    public void setDefaultGitUrl(String defaultGitUrl) {
        this.defaultGitUrl = defaultGitUrl != null ? defaultGitUrl.trim() : "";
    }

    public String getCloneDir() {
        return cloneDir != null && !cloneDir.isEmpty() ? cloneDir : "lark-test";
    }

    public void setCloneDir(String cloneDir) {
        this.cloneDir = cloneDir;
    }
}
