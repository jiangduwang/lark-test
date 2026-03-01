@echo off
setlocal enabledelayedexpansion

echo ===========================================
echo 全量构建（HTTP+RPC 录制回放并存）
echo ===========================================

set SCRIPTS_DIR=%~dp0
set ROOT=%SCRIPTS_DIR%..

:: 1. 先安装 recording-api（主应用与插件共用）
echo [1/3] 安装 recording-api...
cd /d "%ROOT%\recording-api"
call mvn clean install -q
if errorlevel 1 (
    echo 错误: recording-api 构建失败
    pause
    exit /b 1
)

:: 2. 构建主应用
echo [2/3] 构建主应用 (lark-test)...
cd /d "%ROOT%"
call mvn clean package -q -DskipTests
if errorlevel 1 (
    echo 错误: 主应用构建失败
    pause
    exit /b 1
)

:: 3. 构建插件
echo [3/3] 构建录制插件...
cd /d "%ROOT%\recording-plugin"
call mvn clean package -q -DskipTests
if errorlevel 1 (
    echo 错误: 插件构建失败
    pause
    exit /b 1
)

echo ===========================================
echo 全量构建完成（HTTP 与 RPC 录制回放方案已并存）
echo ===========================================
pause
