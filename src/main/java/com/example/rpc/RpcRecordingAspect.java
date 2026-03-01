package com.example.rpc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * RPC 录制与 Mock 切面
 * 拦截 @RpcService 标记的调用：录制时记录入参出参，回放时 mock 返回
 */
@Aspect
@Component
public class RpcRecordingAspect {

    private static final Logger log = LoggerFactory.getLogger(RpcRecordingAspect.class);

    private final ObjectMapper objectMapper;

    public RpcRecordingAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Around("@within(com.example.rpc.RpcService) || @annotation(com.example.rpc.RpcService)")
    public Object aroundRpcCall(ProceedingJoinPoint pjp) throws Throwable {
        RpcService rpcService = getRpcService(pjp);
        String serviceName = rpcService != null && !rpcService.value().isEmpty()
                ? rpcService.value() : pjp.getTarget().getClass().getSimpleName();
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String methodName = sig.getMethod().getName();

        // 回放模式：mock 子调用
        if (RpcRecordingContext.isReplayMode()) {
            Object mock = findAndApplyMock(serviceName, methodName, sig.getReturnType(), sig.getMethod().getGenericReturnType());
            if (mock != null) {
                log.debug("RPC Mock: {}.{} -> {}", serviceName, methodName, mock);
                return mock;
            }
            log.warn("RPC Mock not found for {}.{}, proceeding with real call", serviceName, methodName);
        }

        // 正常执行
        Object result;
        try {
            result = pjp.proceed();
        } catch (Throwable t) {
            if (RpcRecordingContext.getTraceId() != null) {
                recordInvocation(serviceName, methodName, sig, pjp.getArgs(), null, t.getMessage());
            }
            throw t;
        }

        // 录制模式：记录子调用
        if (RpcRecordingContext.getTraceId() != null) {
            recordInvocation(serviceName, methodName, sig, pjp.getArgs(), result, null);
        }

        return result;
    }

    private Object findAndApplyMock(String serviceName, String methodName, Class<?> returnType, Type genericReturnType) {
        List<RpcInvocation> mocks = RpcRecordingContext.getMockInvocations();
        if (mocks == null || mocks.isEmpty()) return null;

        for (RpcInvocation inv : mocks) {
            if (serviceName.equals(inv.getServiceName()) && methodName.equals(inv.getMethodName())) {
                Object mockReturn = inv.getReturnValue();
                if (inv.getException() != null) {
                    throw new RuntimeException("Mock exception: " + inv.getException());
                }
                return deserializeReturn(mockReturn, returnType, genericReturnType);
            }
        }
        return null;
    }

    private Object deserializeReturn(Object mockReturn, Class<?> returnType, Type genericReturnType) {
        if (mockReturn == null) return null;
        if (returnType.isPrimitive() && mockReturn == null) {
            return returnType == boolean.class ? false : 0;
        }
        if (mockReturn instanceof String) {
            try {
                String json = (String) mockReturn;
                if (returnType == boolean.class || returnType == Boolean.class) {
                    return objectMapper.readValue(json, Boolean.class);
                }
                if (returnType == int.class || returnType == Integer.class) {
                    return objectMapper.readValue(json, Integer.class);
                }
                if (returnType == long.class || returnType == Long.class) {
                    return objectMapper.readValue(json, Long.class);
                }
                if (Map.class.isAssignableFrom(returnType)) {
                    return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
                }
                if (List.class.isAssignableFrom(returnType)) {
                    return objectMapper.readValue(json, new TypeReference<List<Object>>() {});
                }
                return objectMapper.readValue(json, returnType);
            } catch (JsonProcessingException e) {
                log.warn("Failed to deserialize mock: {}", e.getMessage());
                return mockReturn;
            }
        }
        return mockReturn;
    }

    private RpcService getRpcService(ProceedingJoinPoint pjp) {
        RpcService onClass = pjp.getTarget().getClass().getAnnotation(RpcService.class);
        if (onClass != null) return onClass;
        try {
            Class<?> type = ((MethodSignature) pjp.getSignature()).getDeclaringType();
            return type.getAnnotation(RpcService.class);
        } catch (Exception e) {
            return null;
        }
    }

    private void recordInvocation(String serviceName, String methodName, MethodSignature sig,
                                  Object[] args, Object result, String exception) {
        List<String> paramTypes = new ArrayList<>();
        for (Class<?> c : sig.getParameterTypes()) {
            paramTypes.add(c.getName());
        }

        List<Object> argList = new ArrayList<>();
        for (Object a : args) {
            argList.add(serialize(a));
        }

        Object returnVal = result != null ? serialize(result) : null;

        RpcInvocation inv = new RpcInvocation();
        inv.setServiceName(serviceName);
        inv.setMethodName(methodName);
        inv.setParameterTypes(paramTypes);
        inv.setArguments(argList);
        inv.setReturnValue(returnVal);
        inv.setException(exception);

        RpcRecordingContext.addSubInvocation(inv);
    }

    private Object serialize(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number || obj instanceof Boolean || obj instanceof String) {
            return obj;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }
}
