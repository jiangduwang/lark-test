@echo off
setlocal enabledelayedexpansion

echo ===========================================
echo 系统集成测试脚本
echo ===========================================

:: 测试管理平台API
echo 测试1: 检查管理平台健康状态
powershell -Command "& {try {$response = Invoke-WebRequest -Uri 'http://localhost:8081/actuator/health' -Method GET -TimeoutSec 5; if($response.StatusCode -eq 200) {Write-Output 'PASS'} else {Write-Output 'FAIL'}} catch {Write-Output 'FAIL'}}" > test_result.txt
set /p HEALTH_CHECK=<test_result.txt
del test_result.txt

if "%HEALTH_CHECK%"=="PASS" (
    echo [PASS] 管理平台健康检查通过
) else (
    echo [FAIL] 管理平台未响应，请确保管理平台正在运行
)

:: 测试插件注册API
echo 测试2: 测试插件注册接口
set TEST_REGISTRATION_DATA={"pluginName":"test-plugin","pluginInstanceId":"test-123","version":"1.0.0","hostInfo":{"hostname":"test-host","ipAddress":"127.0.0.1","osName":"Windows","osVersion":"10"},"managementServerUrl":"http://localhost:8081"}

powershell -Command "& {try {$response = Invoke-WebRequest -Uri 'http://localhost:8081/api/plugins/register' -Method POST -Body '%TEST_REGISTRATION_DATA%' -ContentType 'application/json' -TimeoutSec 5; if($response.StatusCode -eq 200) {Write-Output 'PASS'} else {Write-Output 'FAIL'}} catch {Write-Output 'FAIL'}}" > test_result.txt
set /p REGISTRATION_TEST=<test_result.txt
del test_result.txt

if "%REGISTRATION_TEST%"=="PASS" (
    echo [PASS] 插件注册接口测试通过
) else (
    echo [FAIL] 插件注册接口测试失败
)

:: 测试插件列表API
echo 测试3: 测试插件列表接口
powershell -Command "& {try {$response = Invoke-WebRequest -Uri 'http://localhost:8081/api/plugins' -Method GET -TimeoutSec 5; if($response.StatusCode -eq 200) {Write-Output 'PASS'} else {Write-Output 'FAIL'}} catch {Write-Output 'FAIL'}}" > test_result.txt
set /p PLUGIN_LIST_TEST=<test_result.txt
del test_result.txt

if "%PLUGIN_LIST_TEST%"=="PASS" (
    echo [PASS] 插件列表接口测试通过
) else (
    echo [FAIL] 插件列表接口测试失败
)

:: 测试录制数据上传API
echo 测试4: 测试录制数据上传接口
set TEST_RECORDING_DATA={"traceId":"test-trace-123","timestamp":"2024-03-01T10:00:00","request":{"method":"GET","uri":"/api/test","headers":{},"body":null},"response":{"status":200,"headers":{},"body":"test response"},"hostInfo":{"hostname":"test-host","ipAddress":"127.0.0.1","osName":"Windows","osVersion":"10"}}

powershell -Command "& {try {$response = Invoke-WebRequest -Uri 'http://localhost:8081/api/recordings/upload' -Method POST -Body '%TEST_RECORDING_DATA%' -ContentType 'application/json' -TimeoutSec 5; if($response.StatusCode -eq 200) {Write-Output 'PASS'} else {Write-Output 'FAIL'}} catch {Write-Output 'FAIL'}}" > test_result.txt
set /p RECORDING_UPLOAD_TEST=<test_result.txt
del test_result.txt

if "%RECORDING_UPLOAD_TEST%"=="PASS" (
    echo [PASS] 录制数据上传接口测试通过
) else (
    echo [FAIL] 录制数据上传接口测试失败
)

echo ===========================================
echo 集成测试完成
echo ===========================================
echo 请确保:
echo 1. 管理平台正在运行 (端口 8081)
echo 2. 所有API接口都能正常访问
echo 3. 插件能够成功注册和上报数据
echo ===========================================

pause