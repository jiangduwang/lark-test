package com.example.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务类 - 模拟真实的业务逻辑
 */
@Service
public class UserService {
    
    private final Map<Long, User> userDatabase = new ConcurrentHashMap<>();
    private long userIdCounter = 1L;
    
    public UserService() {
        // 初始化一些测试数据
        createUser("张三", "zhangsan@example.com", 25);
        createUser("李四", "lisi@example.com", 30);
        createUser("王五", "wangwu@example.com", 28);
    }
    
    /**
     * 创建用户
     */
    public User createUser(String name, String email, Integer age) {
        User user = new User();
        user.setId(userIdCounter++);
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        user.setCreateTime(new Date());
        user.setStatus("ACTIVE");
        
        userDatabase.put(user.getId(), user);
        return user;
    }
    
    /**
     * 根据ID获取用户
     */
    public User getUserById(Long id) {
        simulateProcessingDelay();
        return userDatabase.get(id);
    }
    
    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        simulateProcessingDelay();
        return new ArrayList<>(userDatabase.values());
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(Long id, String name, String email, Integer age) {
        User user = userDatabase.get(id);
        if (user != null) {
            if (name != null) user.setName(name);
            if (email != null) user.setEmail(email);
            if (age != null) user.setAge(age);
            user.setUpdateTime(new Date());
        }
        return user;
    }
    
    /**
     * 删除用户
     */
    public boolean deleteUser(Long id) {
        return userDatabase.remove(id) != null;
    }
    
    /**
     * 根据邮箱查找用户
     */
    public User getUserByEmail(String email) {
        simulateProcessingDelay();
        return userDatabase.values().stream()
                .filter(user -> email.equals(user.getEmail()))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 模拟处理延迟
     */
    private void simulateProcessingDelay() {
        try {
            Thread.sleep(50 + new Random().nextInt(100)); // 50-150ms随机延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 用户实体类
     */
    public static class User {
        private Long id;
        private String name;
        private String email;
        private Integer age;
        private String status;
        private Date createTime;
        private Date updateTime;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Date getCreateTime() { return createTime; }
        public void setCreateTime(Date createTime) { this.createTime = createTime; }
        
        public Date getUpdateTime() { return updateTime; }
        public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
        
        @Override
        public String toString() {
            return "User{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", email='" + email + '\'' +
                    ", age=" + age +
                    ", status='" + status + '\'' +
                    ", createTime=" + createTime +
                    ", updateTime=" + updateTime +
                    '}';
        }
    }
}