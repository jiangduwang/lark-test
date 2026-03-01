package com.example.controller;

import com.example.rpc.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 库存接口 - 调用 RPC 服务（模拟 HSF 调用）
 * 用于演示 RPC 录制与 mock 回放
 */
@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    /**
     * 检查库存 - 会触发 RPC 调用
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkStock(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity) {
        boolean available = stockService.checkStock(productId, quantity);
        Map<String, Object> result = new HashMap<>();
        result.put("productId", productId);
        result.put("quantity", quantity);
        result.put("available", available);
        return ResponseEntity.ok(result);
    }

    /**
     * 批量查询库存 - 会触发 RPC 调用
     */
    @GetMapping("/batch")
    public ResponseEntity<Map<String, Object>> getStockBatch(@RequestParam Long[] productIds) {
        Map<Long, Integer> stocks = stockService.getStockBatch(productIds);
        Map<String, Object> result = new HashMap<>();
        result.put("stocks", stocks);
        return ResponseEntity.ok(result);
    }
}
