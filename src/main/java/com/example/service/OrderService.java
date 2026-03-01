package com.example.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 订单服务类 - 模拟电商订单业务逻辑
 */
@Service
public class OrderService {
    
    private final Map<Long, Order> orderDatabase = new ConcurrentHashMap<>();
    private long orderIdCounter = 10001L;
    
    public OrderService() {
        // 初始化一些测试订单数据
        createOrder(1L, Arrays.asList(
            new OrderItem("商品A", new BigDecimal("99.99"), 2),
            new OrderItem("商品B", new BigDecimal("199.99"), 1)
        ));
        
        createOrder(2L, Arrays.asList(
            new OrderItem("商品C", new BigDecimal("59.99"), 3)
        ));
    }
    
    /**
     * 创建订单
     */
    public Order createOrder(Long userId, List<OrderItem> items) {
        Order order = new Order();
        order.setId(orderIdCounter++);
        order.setUserId(userId);
        order.setItems(items);
        
        // 计算总金额
        BigDecimal totalAmount = items.stream()
                .map(item -> item.getPrice().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(totalAmount);
        
        order.setStatus("CREATED");
        order.setCreateTime(new Date());
        
        orderDatabase.put(order.getId(), order);
        return order;
    }
    
    /**
     * 根据订单ID获取订单
     */
    public Order getOrderById(Long orderId) {
        simulateProcessingDelay();
        return orderDatabase.get(orderId);
    }
    
    /**
     * 根据用户ID获取订单列表
     */
    public List<Order> getOrdersByUserId(Long userId) {
        simulateProcessingDelay();
        return orderDatabase.values().stream()
                .filter(order -> userId.equals(order.getUserId()))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有订单
     */
    public List<Order> getAllOrders() {
        simulateProcessingDelay();
        return new ArrayList<>(orderDatabase.values());
    }
    
    /**
     * 更新订单状态
     */
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderDatabase.get(orderId);
        if (order != null) {
            order.setStatus(status);
            order.setUpdateTime(new Date());
        }
        return order;
    }
    
    /**
     * 取消订单
     */
    public boolean cancelOrder(Long orderId) {
        Order order = orderDatabase.get(orderId);
        if (order != null && !"COMPLETED".equals(order.getStatus())) {
            order.setStatus("CANCELLED");
            order.setUpdateTime(new Date());
            return true;
        }
        return false;
    }
    
    /**
     * 根据状态统计订单数量
     */
    public Map<String, Integer> getOrderStatistics() {
        simulateProcessingDelay();
        Map<String, Integer> statistics = new HashMap<>();
        for (Order order : orderDatabase.values()) {
            String status = order.getStatus();
            statistics.put(status, statistics.getOrDefault(status, 0) + 1);
        }
        return statistics;
    }
    
    /**
     * 模拟处理延迟
     */
    private void simulateProcessingDelay() {
        try {
            Thread.sleep(30 + new Random().nextInt(80)); // 30-110ms随机延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 订单实体类
     */
    public static class Order {
        private Long id;
        private Long userId;
        private List<OrderItem> items;
        private BigDecimal totalAmount;
        private String status; // CREATED, PAID, SHIPPED, COMPLETED, CANCELLED
        private Date createTime;
        private Date updateTime;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public List<OrderItem> getItems() { return items; }
        public void setItems(List<OrderItem> items) { this.items = items; }
        
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Date getCreateTime() { return createTime; }
        public void setCreateTime(Date createTime) { this.createTime = createTime; }
        
        public Date getUpdateTime() { return updateTime; }
        public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
        
        @Override
        public String toString() {
            return "Order{" +
                    "id=" + id +
                    ", userId=" + userId +
                    ", items=" + items.size() +
                    ", totalAmount=" + totalAmount +
                    ", status='" + status + '\'' +
                    ", createTime=" + createTime +
                    ", updateTime=" + updateTime +
                    '}';
        }
    }
    
    /**
     * 订单项实体类
     */
    public static class OrderItem {
        private String productName;
        private BigDecimal price;
        private Integer quantity;
        
        public OrderItem() {}
        
        public OrderItem(String productName, BigDecimal price, Integer quantity) {
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }
        
        // Getters and Setters
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        
        @Override
        public String toString() {
            return "OrderItem{" +
                    "productName='" + productName + '\'' +
                    ", price=" + price +
                    ", quantity=" + quantity +
                    '}';
        }
    }
}