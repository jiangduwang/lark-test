@echo off
REM HTTP请求录制回放平台启动脚本

echo ===========================================
echo HTTP请求录制回放平台启动脚本
echo ===========================================

REM 检查Java环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请先安装Java 8或更高版本
    pause
    exit /b 1
)

REM 检查Maven环境
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Maven环境，请先安装Maven
    pause
    exit /b 1
)

REM 编译项目
echo 正在编译项目...
mvn clean compile
if %errorlevel% neq 0 (
    echo 编译失败
    pause
    exit /b 1
)

REM 打包项目
echo 正在打包项目...
mvn package -DskipTests
if %errorlevel% neq 0 (
    echo 打包失败
    pause
    exit /b 1
)

REM 创建必要目录
echo 创建录制目录...
mkdir records 2>nul
mkdir replays 2>nul
mkdir logs 2>nul

REM 启动应用
echo 启动应用...
echo 访问地址: http://localhost:8080
echo API文档请查看 README.md
echo 按 Ctrl+C 停止应用
echo ===========================================

java -jar target/lark-test-1.0-SNAPSHOT.jar

pause