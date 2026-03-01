package com.example.plugin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 插件配置类
 */
@Configuration
public class PluginConfiguration {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}