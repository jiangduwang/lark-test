package com.example.plugin.recording;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 插件版RPC调用记录
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PluginRpcInvocation {

    private String serviceName;
    private String methodName;
    private List<String> parameterTypes;
    private List<Object> arguments;
    private Object returnValue;
    private String exception;

    public PluginRpcInvocation() {
    }

    public PluginRpcInvocation(String serviceName, String methodName, List<String> parameterTypes,
                              List<Object> arguments, Object returnValue) {
        this.serviceName = serviceName;
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.arguments = arguments;
        this.returnValue = returnValue;
    }

    // Getters and Setters
    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public List<String> getParameterTypes() {
        return parameterTypes;
    }

    public void setParameterTypes(List<String> parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    public List<Object> getArguments() {
        return arguments;
    }

    public void setArguments(List<Object> arguments) {
        this.arguments = arguments;
    }

    public Object getReturnValue() {
        return returnValue;
    }

    public void setReturnValue(Object returnValue) {
        this.returnValue = returnValue;
    }

    public String getException() {
        return exception;
    }

    public void setException(String exception) {
        this.exception = exception;
    }

    /** 生成调用标识，用于 mock 匹配 */
    public String getIdentity() {
        return serviceName + "#" + methodName;
    }
}