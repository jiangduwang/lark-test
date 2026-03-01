package com.example.management.config;

import com.example.management.service.PluginManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * 调度配置
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {

    @Autowired
    private PluginManagementService pluginManagementService;

    /**
     * 每分钟检查一次离线插件
     */
    @Scheduled(fixedRate = 60000)
    public void checkOfflinePlugins() {
        pluginManagementService.checkOfflinePlugins();
    }
}