package com.example.rpc;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 库存服务实现 - 模拟 HSF Provider
 */
@Service
@RpcService("stockService")
public class StockServiceImpl implements StockService {

    private final Map<Long, Integer> stockDb = new ConcurrentHashMap<>();

    public StockServiceImpl() {
        stockDb.put(1001L, 100);
        stockDb.put(1002L, 50);
        stockDb.put(1003L, 200);
    }

    @Override
    public boolean checkStock(Long productId, Integer quantity) {
        try {
            Thread.sleep(20); // 模拟网络延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Integer stock = stockDb.getOrDefault(productId, 0);
        return stock >= (quantity != null ? quantity : 0);
    }

    @Override
    public boolean deductStock(Long productId, Integer quantity) {
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return stockDb.computeIfPresent(productId, (k, v) -> v >= quantity ? v - quantity : v) != null;
    }

    @Override
    public Map<Long, Integer> getStockBatch(Long[] productIds) {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Map<Long, Integer> result = new HashMap<>();
        if (productIds != null) {
            for (Long id : productIds) {
                result.put(id, stockDb.getOrDefault(id, 0));
            }
        }
        return result;
    }
}
