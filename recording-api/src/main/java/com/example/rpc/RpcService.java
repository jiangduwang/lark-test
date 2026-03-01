package com.example.rpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记为 RPC 服务（类似 HSF/Dubbo 接口）
 * 被此注解标记的接口/方法会被录制，回放时 mock 子调用
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RpcService {
    String value() default "";
}
