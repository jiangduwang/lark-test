package com.example;

import com.example.recording.RecordingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * HTTP请求录制回放平台主应用类
 * 内置HTTP请求录制与回放功能
 */
@SpringBootApplication
@EnableConfigurationProperties(RecordingProperties.class)
public class HttpRecordingPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(HttpRecordingPlatformApplication.class, args);
        System.out.println("===========================================");
        System.out.println("HTTP请求录制回放平台启动成功!");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("API接口文档:");
        System.out.println("  GET    /api/users             - 获取所有用户");
        System.out.println("  GET    /api/users/{id}        - 根据ID获取用户");
        System.out.println("  POST   /api/users             - 创建用户");
        System.out.println("  PUT    /api/users/{id}        - 更新用户");
        System.out.println("  DELETE /api/users/{id}        - 删除用户");
        System.out.println("  GET    /api/users/email/{email} - 根据邮箱查找用户");
        System.out.println("  GET    /api/users/{userId}/orders - 获取用户订单");
        System.out.println("  GET    /api/users/dashboard/{userId} - 用户仪表板");
        System.out.println("  GET    /api/users/health      - 健康检查");
        System.out.println("  GET    /api/stock/check       - 库存检查(RPC)");
        System.out.println("  GET    /api/stock/batch       - 批量库存(RPC)");
        System.out.println("录制回放 API:");
        System.out.println("  GET    /api/recording/list     - 录制列表");
        System.out.println("  GET    /api/recording/{file}   - 录制详情");
        System.out.println("  POST   /api/recording/replay/{file} - 回放");
        System.out.println("  POST   /api/recording/replay-batch  - 批量回放");
        System.out.println("  前端页面: http://localhost:8080/recording.html (录制)");
        System.out.println("            http://localhost:8080/users.html (用户管理)");
        System.out.println("===========================================");
    }
}