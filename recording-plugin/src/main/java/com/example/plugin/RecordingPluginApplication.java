package com.example.plugin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 录制插件主应用类
 * 作为独立的Spring Boot应用运行，可以被注入到目标应用中
 */
@SpringBootApplication
@EnableConfigurationProperties(PluginProperties.class)
@EnableAsync
public class RecordingPluginApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecordingPluginApplication.class, args);
    }
}