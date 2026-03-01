package com.example.management;

import com.example.management.config.PluginInstallProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 管理平台主应用类
 * 负责插件管理、数据收集和展示
 */
@SpringBootApplication
@EnableConfigurationProperties(PluginInstallProperties.class)
public class ManagementPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManagementPlatformApplication.class, args);
        System.out.println("===========================================");
        System.out.println("录制插件管理平台启动成功!");
        System.out.println("访问地址: http://localhost:8081");
        System.out.println("API接口:");
        System.out.println("  POST   /api/plugins/register      - 插件注册");
        System.out.println("  DELETE /api/plugins/unregister/{id} - 插件注销");
        System.out.println("  POST   /api/plugins/heartbeat     - 插件心跳");
        System.out.println("  GET    /api/plugins               - 插件列表");
        System.out.println("  POST   /api/recordings/upload     - 上传录制数据");
        System.out.println("  GET    /api/recordings            - 录制数据列表");
        System.out.println("===========================================");
    }
}