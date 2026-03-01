package com.example.controller;

import com.example.service.UserService;
import com.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器 - 提供RESTful API接口用于测试录制功能
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 获取所有用户
     */
    @GetMapping
    public ResponseEntity<List<UserService.User>> getAllUsers() {
        List<UserService.User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserService.User> getUserById(@PathVariable Long id) {
        UserService.User user = userService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public ResponseEntity<UserService.User> createUser(@RequestBody CreateUserRequest request) {
        UserService.User user = userService.createUser(
            request.getName(), 
            request.getEmail(), 
            request.getAge()
        );
        return ResponseEntity.ok(user);
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserService.User> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        UserService.User user = userService.updateUser(
            id, 
            request.getName(), 
            request.getEmail(), 
            request.getAge()
        );
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 根据邮箱查找用户
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<UserService.User> getUserByEmail(@PathVariable String email) {
        UserService.User user = userService.getUserByEmail(email);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 获取用户的订单列表
     */
    @GetMapping("/{userId}/orders")
    public ResponseEntity<List<OrderService.Order>> getUserOrders(@PathVariable Long userId) {
        List<OrderService.Order> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }
    
    /**
     * 综合查询接口 - 模拟复杂的业务场景
     */
    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<Map<String, Object>> getUserDashboard(@PathVariable Long userId) {
        Map<String, Object> dashboard = new HashMap<>();
        
        // 获取用户信息
        UserService.User user = userService.getUserById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        dashboard.put("user", user);
        
        // 获取用户订单
        List<OrderService.Order> orders = orderService.getOrdersByUserId(userId);
        dashboard.put("orders", orders);
        
        // 订单统计
        Map<String, Integer> orderStats = orderService.getOrderStatistics();
        dashboard.put("orderStatistics", orderStats);
        
        // 用户统计信息
        Map<String, Object> userStats = new HashMap<>();
        userStats.put("totalUsers", userService.getAllUsers().size());
        userStats.put("userOrdersCount", orders.size());
        dashboard.put("userStatistics", userStats);
        
        return ResponseEntity.ok(dashboard);
    }
    
    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", String.valueOf(System.currentTimeMillis()));
        health.put("service", "User Service");
        return ResponseEntity.ok(health);
    }
    
    /**
     * 创建用户请求DTO
     */
    public static class CreateUserRequest {
        private String name;
        private String email;
        private Integer age;
        
        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
    }
    
    /**
     * 更新用户请求DTO
     */
    public static class UpdateUserRequest {
        private String name;
        private String email;
        private Integer age;
        
        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
    }
}