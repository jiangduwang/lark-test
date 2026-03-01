# HTTP请求录制回放平台测试脚本 (PowerShell版本)

Write-Host "===========================================" -ForegroundColor Green
Write-Host "开始测试HTTP请求录制回放平台" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green

# 1. 编译项目
Write-Host "1. 编译项目..." -ForegroundColor Yellow
try {
    mvn clean compile
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ 编译失败" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ 编译成功" -ForegroundColor Green
} catch {
    Write-Host "❌ Maven命令执行失败: $_" -ForegroundColor Red
    exit 1
}

# 2. 打包项目
Write-Host "2. 打包项目..." -ForegroundColor Yellow
try {
    mvn package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ 打包失败" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ 打包成功" -ForegroundColor Green
} catch {
    Write-Host "❌ Maven命令执行失败: $_" -ForegroundColor Red
    exit 1
}

# 3. 创建必要的目录
Write-Host "3. 创建录制目录..." -ForegroundColor Yellow
New-Item -ItemType Directory -Path "records" -Force | Out-Null
New-Item -ItemType Directory -Path "replays" -Force | Out-Null
New-Item -ItemType Directory -Path "logs" -Force | Out-Null
Write-Host "✅ 目录创建完成" -ForegroundColor Green

# 4. 启动应用（后台运行）
Write-Host "4. 启动应用..." -ForegroundColor Yellow
Start-Process -FilePath "java" -ArgumentList "-jar", "target/lark-test-1.0-SNAPSHOT.jar" -PassThru
Start-Sleep -Seconds 15  # 等待应用启动

# 5. 测试健康检查接口
Write-Host "5. 测试健康检查接口..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/health" -Method Get
    $response | ConvertTo-Json
    Write-Host "✅ 健康检查通过" -ForegroundColor Green
} catch {
    Write-Host "❌ 健康检查失败: $_" -ForegroundColor Red
}

# 6. 测试用户相关接口
Write-Host "6. 测试用户接口..." -ForegroundColor Yellow

# 获取所有用户
Write-Host "  测试获取所有用户..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host ""
} catch {
    Write-Host "❌ 获取用户列表失败: $_" -ForegroundColor Red
}

# 根据ID获取用户
Write-Host "  测试根据ID获取用户..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/1" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host ""
} catch {
    Write-Host "❌ 根据ID获取用户失败: $_" -ForegroundColor Red
}

# 创建新用户
Write-Host "  测试创建用户..." -ForegroundColor Cyan
try {
    $userData = @{
        name = "测试用户"
        email = "test@example.com"
        age = 25
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post -Body $userData -ContentType "application/json"
    $response | ConvertTo-Json -Depth 3
    Write-Host ""
} catch {
    Write-Host "❌ 创建用户失败: $_" -ForegroundColor Red
}

# 根据邮箱查找用户
Write-Host "  测试根据邮箱查找用户..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/email/test@example.com" -Method Get
    $response | ConvertTo-Json -Depth 3
    Write-Host ""
} catch {
    Write-Host "❌ 根据邮箱查找用户失败: $_" -ForegroundColor Red
}

# 7. 测试复杂业务场景
Write-Host "7. 测试复杂业务场景..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users/dashboard/1" -Method Get
    $response | ConvertTo-Json -Depth 5
    Write-Host ""
} catch {
    Write-Host "❌ 复杂业务场景测试失败: $_" -ForegroundColor Red
}

# 8. 查看录制文件
Write-Host "8. 查看录制文件..." -ForegroundColor Yellow
Get-ChildItem -Path "records" -File -ErrorAction SilentlyContinue | Format-Table Name, Length, CreationTime

# 8.1 测试录制列表和回放接口
Write-Host "8.1 测试录制回放API..." -ForegroundColor Yellow
try {
    $recordings = Invoke-RestMethod -Uri "http://localhost:8080/api/recording/list" -Method Get
    Write-Host "  录制数量: $($recordings.Count)" -ForegroundColor Cyan
    if ($recordings.Count -gt 0) {
        $firstRecord = $recordings[0]
        Write-Host "  回放第一个录制: $firstRecord" -ForegroundColor Cyan
        $replayResult = Invoke-RestMethod -Uri "http://localhost:8080/api/recording/replay/$firstRecord" -Method Post
        $replayResult | ConvertTo-Json -Depth 3
        Write-Host "  ✅ 回放成功" -ForegroundColor Green
    }
} catch {
    Write-Host "  录制回放API测试: $_" -ForegroundColor Yellow
}

# 9. 查看应用进程并关闭
Write-Host "9. 关闭应用..." -ForegroundColor Yellow
$processes = Get-Process -Name "java" -ErrorAction SilentlyContinue
foreach ($process in $processes) {
    if ($process.MainWindowTitle -like "*lark-test*") {
        Stop-Process -Id $process.Id -Force
        Write-Host "✅ 应用已关闭" -ForegroundColor Green
    }
}

Write-Host "===========================================" -ForegroundColor Green
Write-Host "测试结束，请查看 records 目录中的录制文件" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Green