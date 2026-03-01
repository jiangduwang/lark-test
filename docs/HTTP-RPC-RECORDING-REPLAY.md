# HTTP 与 RPC 录制回放并存方案

## 概述

本方案中 **HTTP 录制/回放** 与 **RPC 录制/回放** 同时生效、共用同一链路：

- **HTTP**：由 Servlet 过滤器拦截请求/响应，记录 method、uri、headers、body、status 等。
- **RPC**：由 AOP 切面拦截 `@RpcService` 标记的调用，记录入参、出参（或异常），并挂到当前 HTTP 请求的同一 trace 下。

回放时：先按录制文件重放 HTTP 请求，并在请求头中携带 RPC mock 数据；RPC 切面在回放模式下直接返回 mock，不再发起真实 RPC。

## 架构要点

### 1. 共用上下文（recording-api）

- **RpcRecordingContext**（ThreadLocal）：存当前请求的 `traceId`、本请求内的 RPC 子调用列表、回放时的 mock 列表。
- **RpcInvocation**：单次 RPC 调用的入参/出参 DTO（serviceName、methodName、arguments、returnValue、exception）。
- **RpcService**：注解，标记需要录制/回放的 RPC 接口或方法。

主应用与插件均依赖 `recording-api`，因此 **HTTP 与 RPC 录制在同一个 trace 下并存**。

### 2. 主应用（lark-test）

| 组件 | 作用 |
|------|------|
| **HttpRecordingFilter** (Order 1) | 设置 `traceId`，录制 HTTP；在 finally 中取 `RpcRecordingContext.getSubInvocations()` 并写入 `RecordingRecord`，再 `clear()`。 |
| **RpcRecordingAspect** | 若当前有 `traceId`，则把每次 `@RpcService` 调用记入 `RpcRecordingContext`。 |
| **RpcReplayFilter** (Order 0) | 读取请求头 `X-Replay-Mock-Data`（base64 JSON），设置回放模式与 mock 列表。 |
| **ReplayService** | 按录制文件重放 HTTP，并把 `subInvocations` 放入 `X-Replay-Mock-Data` 头。 |

录制结果：一条 HTTP 记录 + 其下的多条 RPC 子调用（`RecordingRecord.subInvocations`）。  
回放：HTTP 重放 + RPC 全部走 mock，实现 **HTTP 与 RPC 录制回放并存**。

### 3. 插件（recording-plugin）

- **PluginHttpRecordingFilter** (Order 2)：在入口设置 `RpcRecordingContext.setTraceId(traceId)`；在 finally 中调用 `RpcRecordingContext.getSubInvocations()` 得到当前请求的 RPC 列表，转成 `PluginRpcInvocation` 写入 `PluginRecordingRecord` 并上报平台。
- 与主应用同 JVM 时，RPC 由主应用的 **RpcRecordingAspect** 写入上下文，插件只读并上报，不重复录制。

因此插件侧同样是 **HTTP + RPC 并存** 的一条录制（含 request/response + subInvocations）。

### 4. 过滤器顺序

- **Order 0**：RpcReplayFilter（回放时注入 mock）。
- **Order 1**：主应用 HttpRecordingFilter（设 traceId、写主应用录制文件、clear 上下文）。
- **Order 2**：插件 PluginHttpRecordingFilter（读 RPC 列表、写插件录制并上报）。

这样插件在 finally 中能先拿到 `getSubInvocations()` 的副本，主应用再在 finally 中 `clear()`，两者都能拿到完整 RPC 列表。

## 使用方式

### 主应用内（仅主应用、无插件）

- 开启录制后，HTTP 请求及其过程中的 `@RpcService` 调用会一起写入一条 `RecordingRecord`（含 `subInvocations`）。
- 回放时调用 ReplayService，会重放 HTTP 并携带 RPC mock 头；RpcReplayFilter + RpcRecordingAspect 使 RPC 走 mock，实现 **HTTP 与 RPC 录制回放并存**。

### 主应用 + 插件（同 JVM）

- 主应用与插件均依赖 `recording-api`，共用 `RpcRecordingContext`。
- 主应用：仍得到完整 HTTP + RPC 录制并可用于本地回放。
- 插件：得到同一条请求的 HTTP + RPC 录制并上报平台（request/response + subInvocations）。

### 仅插件（独立进程）

- 仅 HTTP 被录制（该进程内无 `@RpcService` 或未引入 RpcRecordingAspect），RPC 列表为空；平台仍可收到 HTTP 入参/出参。

## 构建顺序

`recording-api` 被主应用和插件依赖，需先安装到本地仓库：

```bash
# 1. 先构建并安装 recording-api
mvn clean install -f recording-api/pom.xml

# 2. 再构建主应用、插件、管理平台
mvn clean package -f pom.xml
mvn clean package -f recording-plugin/pom.xml
mvn clean package -f management-platform/pom.xml
```

或使用脚本（若已提供）：

```bash
scripts/build-all.bat
```

## 小结

- **HTTP 与 RPC 录制回放方案并存**：通过共用 `recording-api` 的 `RpcRecordingContext` 与 `RpcInvocation`，在同一条 HTTP 请求下同时录制 RPC 子调用，回放时 HTTP 重放 + RPC mock。
- 主应用负责：录制（HTTP + RPC）、回放（HTTP + RPC mock）、本地存储。
- 插件负责：在同 JVM 下复用同一上下文，录制 HTTP + RPC 并上报平台；独立部署时仅 HTTP 录制并上报。
