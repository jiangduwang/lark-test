package com.example.rpc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RPC 录制/回放上下文（ThreadLocal）
 * 供 HTTP 录制过滤器与 RPC 切面共用，实现 HTTP + RPC 录制回放并存。
 */
public class RpcRecordingContext {

    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> REPLAY_MODE = new ThreadLocal<>();
    private static final ThreadLocal<List<RpcInvocation>> SUB_INVOCATIONS = new ThreadLocal<>();
    private static final ThreadLocal<List<RpcInvocation>> MOCK_INVOCATIONS = new ThreadLocal<>();

    public static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }

    public static String getTraceId() {
        return TRACE_ID.get();
    }

    public static void setReplayMode(boolean replay) {
        REPLAY_MODE.set(replay);
    }

    public static boolean isReplayMode() {
        return Boolean.TRUE.equals(REPLAY_MODE.get());
    }

    public static void setMockInvocations(List<RpcInvocation> mocks) {
        MOCK_INVOCATIONS.set(mocks);
    }

    public static List<RpcInvocation> getMockInvocations() {
        return MOCK_INVOCATIONS.get();
    }

    public static void addSubInvocation(RpcInvocation inv) {
        List<RpcInvocation> list = SUB_INVOCATIONS.get();
        if (list == null) {
            list = new ArrayList<>();
            SUB_INVOCATIONS.set(list);
        }
        list.add(inv);
    }

    /** 返回当前子调用列表的副本，不清理。供插件等在后置逻辑中读取并与 HTTP 记录一起上报。 */
    public static List<RpcInvocation> getSubInvocations() {
        List<RpcInvocation> list = SUB_INVOCATIONS.get();
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    /** 获取并清空子调用列表。供主应用 HTTP 过滤器在 finally 中调用。 */
    public static List<RpcInvocation> getAndClearSubInvocations() {
        List<RpcInvocation> list = SUB_INVOCATIONS.get();
        SUB_INVOCATIONS.remove();
        return list != null ? list : new ArrayList<>();
    }

    public static void clear() {
        TRACE_ID.remove();
        REPLAY_MODE.remove();
        SUB_INVOCATIONS.remove();
        MOCK_INVOCATIONS.remove();
    }
}
