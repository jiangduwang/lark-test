package com.example.rpc;

import com.example.rpc.RpcService;

import java.util.Map;

/**
 * 库存 RPC 服务 - 模拟 HSF/Dubbo 远程调用
 * 类似阿里 HSF 的 service 接口
 */
@RpcService("stockService")
public interface StockService {

    /**
     * 检查库存
     */
    boolean checkStock(Long productId, Integer quantity);

    /**
     * 扣减库存
     */
    boolean deductStock(Long productId, Integer quantity);

    /**
     * 获取商品库存
     */
    Map<Long, Integer> getStockBatch(Long[] productIds);
}
