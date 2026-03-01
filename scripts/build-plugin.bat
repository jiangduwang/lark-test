@echo off
setlocal enabledelayedexpansion

echo ===========================================
echo 构建录制插件项目
echo ===========================================

:: 设置变量
set MAVEN_CMD=mvn
set PLUGIN_DIR=%~dp0..\recording-plugin
set OUTPUT_DIR=%~dp0..\target

:: 检查Maven是否可用
echo 检查Maven环境...
%MAVEN_CMD% -v >nul 2>&1
if errorlevel 1 (
    echo 错误: 未找到Maven命令
    echo 请确保Maven已正确安装并添加到PATH环境变量
    pause
    exit /b 1
)

:: 创建输出目录
if not exist "%OUTPUT_DIR%" (
    mkdir "%OUTPUT_DIR%"
)

:: 进入插件目录
cd /d "%PLUGIN_DIR%"

:: 清理并构建项目
echo 清理项目...
%MAVEN_CMD% clean

echo 构建插件JAR...
%MAVEN_CMD% package -DskipTests

:: 检查构建结果
if exist "target\recording-plugin-1.0.0-exec.jar" (
    echo 复制JAR文件到输出目录...
    copy "target\recording-plugin-1.0.0-exec.jar" "%OUTPUT_DIR%\recording-plugin-1.0.0.jar"
    echo 构建成功! JAR文件位置: %OUTPUT_DIR%\recording-plugin-1.0.0.jar
) else (
    echo 错误: 构建失败，未找到JAR文件
    pause
    exit /b 1
)

echo ===========================================
echo 构建完成!
echo ===========================================
pause