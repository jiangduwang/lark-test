@echo off
setlocal enabledelayedexpansion

echo ===========================================
echo 录制插件安装脚本
echo ===========================================

:: 设置变量
set PLUGIN_NAME=recording-plugin
set PLUGIN_VERSION=1.0.0
set MANAGEMENT_SERVER_URL=http://localhost:8081
set INSTALL_DIR=%~dp0plugin-install
set PLUGIN_JAR=%INSTALL_DIR%\%PLUGIN_NAME%-%PLUGIN_VERSION%.jar

:: 创建安装目录
if not exist "%INSTALL_DIR%" (
    mkdir "%INSTALL_DIR%"
    echo 创建安装目录: %INSTALL_DIR%
)

:: 检查插件JAR是否存在
if not exist "%PLUGIN_JAR%" (
    echo 错误: 插件JAR文件不存在: %PLUGIN_JAR%
    echo 请先构建插件项目
    pause
    exit /b 1
)

:: 检查管理平台是否运行
echo 检查管理平台连接...
powershell -Command "& {try {Invoke-WebRequest -Uri '%MANAGEMENT_SERVER_URL%/actuator/health' -Method GET -TimeoutSec 5 | Out-Null; Write-Output 'OK'} catch {Write-Output 'FAILED'}}" > temp_check.txt
set /p PLATFORM_STATUS=<temp_check.txt
del temp_check.txt

if "%PLATFORM_STATUS%"=="FAILED" (
    echo 警告: 无法连接到管理平台 (%MANAGEMENT_SERVER_URL%)
    echo 请确保管理平台正在运行
    set /p CONTINUE=是否继续安装? (y/n): 
    if /i not "%CONTINUE%"=="y" (
        echo 安装取消
        pause
        exit /b 1
    )
)

:: 创建插件配置文件
echo 创建插件配置文件...
(
    echo server.port=0
    echo plugin.recording.enabled=true
    echo plugin.recording.management-server-url=%MANAGEMENT_SERVER_URL%
    echo plugin.recording.plugin-name=%PLUGIN_NAME%
    echo plugin.recording.version=%PLUGIN_VERSION%
    echo plugin.recording.heartbeat-interval=30
    echo plugin.recording.max-request-body-size=1024
    echo plugin.recording.max-response-body-size=1024
    echo plugin.recording.methods=GET,POST,PUT,DELETE,PATCH
    echo plugin.recording.include-paths=/api/
    echo plugin.recording.exclude-paths=/actuator/,/plugin/
    echo plugin.recording.rpc-recording-enabled=true
    echo logging.level.com.example.plugin=DEBUG
) > "%INSTALL_DIR%\application.properties"

:: 创建启动脚本
echo 创建启动脚本...
(
    echo @echo off
    echo cd /d "%%~dp0"
    echo echo 启动录制插件...
    echo java -jar "%PLUGIN_JAR%" --spring.config.location=application.properties
    echo pause
) > "%INSTALL_DIR%\start-plugin.bat"

:: 创建停止脚本
echo 创建停止脚本...
(
    echo @echo off
    echo echo 停止录制插件...
    echo for /f "tokens=5" %%%%i in ^('netstat -ano ^| findstr :[0-9]* ^| findstr LISTENING'^) do ^(
    echo     taskkill /PID %%%%i /F 2^>nul
    echo ^)
    echo echo 插件已停止
    echo pause
) > "%INSTALL_DIR%\stop-plugin.bat"

:: 创建安装信息文件
echo 创建安装信息...
(
    echo 插件名称: %PLUGIN_NAME%
    echo 插件版本: %PLUGIN_VERSION%
    echo 管理平台地址: %MANAGEMENT_SERVER_URL%
    echo 安装时间: %date% %time%
    echo 安装目录: %INSTALL_DIR%
) > "%INSTALL_DIR%\install-info.txt"

echo ===========================================
echo 插件安装完成!
echo ===========================================
echo 安装目录: %INSTALL_DIR%
echo 启动插件: 运行 start-plugin.bat
echo 停止插件: 运行 stop-plugin.bat
echo 配置文件: application.properties
echo ===========================================

pause