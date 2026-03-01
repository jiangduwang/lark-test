@echo off
setlocal enabledelayedexpansion

echo ===========================================
echo 一键部署录制系统
echo ===========================================

:: 设置变量
set SCRIPTS_DIR=%~dp0
set PROJECT_ROOT=%SCRIPTS_DIR%..
set TARGET_DIR=%PROJECT_ROOT%\target

echo 步骤1: 构建插件...
call "%SCRIPTS_DIR%build-plugin.bat"
if errorlevel 1 (
    echo 错误: 插件构建失败
    pause
    exit /b 1
)

echo 步骤2: 安装插件...
call "%SCRIPTS_DIR%install-plugin.bat"
if errorlevel 1 (
    echo 错误: 插件安装失败
    pause
    exit /b 1
)

echo ===========================================
echo 部署完成!
echo ===========================================
echo 下一步操作:
echo 1. 启动管理平台 (运行 management-platform 项目)
echo 2. 启动插件 (进入 plugin-install 目录，运行 start-plugin.bat)
echo 3. 访问管理平台界面 http://localhost:8081
echo ===========================================

pause