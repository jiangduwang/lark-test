# 录制插件管理系统

这是一个插件化的HTTP请求录制回放系统，包含录制插件和管理平台两个部分。

## 核心与平台职责分离

| 职责 | 录制插件 (recording-plugin) | 管理平台 (management-platform) |
|------|-----------------------------|----------------------------------|
| **核心能力** | 在安装的机器上自动拦截 HTTP / RPC 请求，录制请求入参和出参 | — |
| **安装/解绑** | 启动时向平台注册（视为在该机器上“安装”）；关闭时注销 | 提供「安装」：接收插件注册；提供「解绑」：注销指定插件 |
| **请求出入参** | 每条录制异步上报到平台（入参、出参、RPC 子调用） | 仅接收并存储、按 IP/插件/时间查询与展示 |

- **插件**：只关心拦截、录制、上报，不负责存储与展示。
- **平台**：只关心「给哪台机器安装/解绑插件」以及「接收并展示插件上报的请求出入参」，不包含录制逻辑。

## 系统架构

### 核心组件

1. **录制插件 (recording-plugin)**
   - 独立的Spring Boot应用（可部署在目标机器上）
   - 自动拦截该机器上的 HTTP 请求（及同进程内 RPC，若接入）
   - 向管理平台注册、心跳、**上报每条录制的入参/出参**
   - 支持按路径、方法、IP 等过滤

2. **管理平台 (management-platform)**
   - **安装插件**：接收插件注册（对应「给某 IP 的机器安装插件」）
   - **解绑插件**：插件注销或平台主动注销
   - **接收请求出入参**：接收插件上报的录制数据，支持按主机 IP、插件 ID、时间等查询与展示

## 快速开始

### 1. 一键部署

```bash
# 运行一键部署脚本
scripts\deploy-all.bat
```

该脚本会自动完成以下步骤：
- 构建录制插件JAR包
- 安装插件到指定目录
- 生成启动脚本和配置文件

### 2. 启动系统

#### 启动管理平台
```bash
# 在 management-platform 目录下运行
mvn spring-boot:run
```

或者直接运行编译后的JAR：
```bash
java -jar management-platform-1.0.0.jar
```

#### 启动录制插件
```bash
# 进入插件安装目录
cd plugin-install

# 启动插件
start-plugin.bat
```

### 3. 验证部署

访问管理平台界面：
```
http://localhost:8081
```

打开后即可使用前端页面：
- **插件管理**：查看已注册插件（可按主机 IP 筛选）、解绑插件、查看在线/离线统计。
- **录制数据**：按主机 IP 或插件 ID 查询录制列表，点击「详情」查看请求入参、出参及 RPC 子调用。

## API接口说明

### 管理平台API

#### 插件管理（安装 / 解绑 / 查询）
- `POST /api/plugins/register` - 插件注册（安装：插件启动时调用）
- `DELETE /api/plugins/unregister/{pluginInstanceId}` - 插件注销（解绑）
- `POST /api/plugins/heartbeat` - 插件心跳
- `GET /api/plugins` - 获取所有插件（可选 `?hostIp=1.2.3.4` 按机器 IP 筛选）
- `GET /api/plugins/{pluginInstanceId}` - 按 ID 获取插件
- `GET /api/plugins/stats` - 插件统计

#### 录制数据（接收插件上报的请求入参/出参）
- `POST /api/recordings/upload` - 插件上报单条录制（入参、出参、RPC 子调用）
- `GET /api/recordings` - 录制列表
- `GET /api/recordings/{id}` - 按 ID 获取
- `GET /api/recordings/plugin/{pluginInstanceId}` - 按插件获取
- `GET /api/recordings/host/{hostIp}` - **按主机 IP 获取**（选择某台机器的录制）
- `GET /api/recordings/stats` - 统计

### 插件配置

插件的主要配置项：

```yaml
plugin:
  recording:
    enabled: true                    # 是否启用录制
    management-server-url: http://localhost:8081  # 管理平台地址
    plugin-name: recording-plugin    # 插件名称
    version: 1.0.0                  # 插件版本
    heartbeat-interval: 30          # 心跳间隔(秒)
    max-request-body-size: 1024     # 最大请求体大小(KB)
    max-response-body-size: 1024    # 最大响应体大小(KB)
    methods:                        # 要录制的HTTP方法
      - GET
      - POST
      - PUT
      - DELETE
      - PATCH
    include-paths:                  # 包含的路径前缀
      - /api/
    exclude-paths:                  # 排除的路径
      - /actuator/
      - /plugin/
    rpc-recording-enabled: true     # 是否录制RPC调用
```

## 系统特性

### 插件特性
- **自动注册**: 插件启动时自动向管理平台注册
- **心跳检测**: 定期发送心跳保持连接状态
- **配置热更新**: 支持运行时动态更新配置
- **轻量级**: 独立运行，不影响宿主应用性能

### 管理平台特性
- **集中管理**: 统一管理多个插件实例
- **实时监控**: 实时显示插件状态和健康情况
- **数据聚合**: 收集和展示来自各插件的录制数据
- **灵活查询**: 支持按插件、主机、时间等维度查询

## 开发指南

### 构建项目（HTTP 与 RPC 录制回放并存）

主应用与插件依赖共用模块 **recording-api**，需先安装再构建：

```bash
# 方式一：使用脚本（推荐）
scripts\build-all.bat

# 方式二：手动
cd recording-api && mvn clean install
cd .. && mvn clean package
cd recording-plugin && mvn clean package
cd ..\management-platform && mvn clean package
```

详见 [HTTP 与 RPC 录制回放并存方案](docs/HTTP-RPC-RECORDING-REPLAY.md)。

#### 构建录制插件
```bash
cd recording-plugin
mvn clean package
```

#### 构建管理平台
```bash
cd management-platform
mvn clean package
```

### 自定义开发

#### 扩展录制功能
1. 修改 `recording-plugin` 中的相关类
2. 重新构建插件JAR包
3. 替换已部署的插件文件

#### 扩展管理功能
1. 在 `management-platform` 中添加新的Controller和服务
2. 重新构建管理平台JAR包
3. 重启管理平台服务

## 故障排除

### 常见问题

1. **插件无法注册到管理平台**
   - 检查管理平台是否正常运行
   - 确认网络连接和防火墙设置
   - 查看插件日志中的错误信息

2. **录制数据未上传**
   - 检查插件配置中的管理平台地址
   - 确认插件已成功注册
   - 查看网络连接状态

3. **管理平台启动失败**
   - 检查端口8081是否被占用
   - 确认Java环境和依赖库
   - 查看启动日志中的错误信息

### 日志查看

- 插件日志: 查看插件安装目录下的日志文件
- 管理平台日志: 控制台输出或配置的日志文件

## 安全考虑

1. **网络安全**
   - 建议在内网环境中部署
   - 配置适当的防火墙规则
   - 使用HTTPS加密通信

2. **数据安全**
   - 录制数据包含敏感信息，需要妥善保管
   - 定期清理过期的录制数据
   - 限制对管理平台的访问权限

## 版本历史

- **v1.0.0** (2024-03-01)
  - 初始版本发布
  - 支持基本的录制和管理功能
  - 实现插件化架构

## 许可证

本项目采用MIT许可证。