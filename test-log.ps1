[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

# 登录
$loginBody = '{"username":"admin","password":"admin123"}'
$loginRes = Invoke-WebRequest -Uri 'http://localhost:8080/api/login' -Method POST -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($loginBody)) -TimeoutSec 10 -UseBasicParsing
$loginJson = [System.Text.Encoding]::UTF8.GetString($loginRes.RawContentStream.ToArray()) | ConvertFrom-Json
$token = $loginJson.data.token
Write-Host "TOKEN OK"

# 执行一个写操作：发布 Agent
$listRes = Invoke-WebRequest -Uri 'http://localhost:8080/api/agent-list?page=1&pageSize=10' -Method GET -Headers @{ Authorization = $token } -TimeoutSec 10 -UseBasicParsing
$listJson = [System.Text.Encoding]::UTF8.GetString($listRes.RawContentStream.ToArray()) | ConvertFrom-Json
$agentId = $listJson.data.list[0].id
Write-Host "AGENT_ID=$agentId"

# 发布 Agent（会触发 @OperationLogger）
try {
    $pubRes = Invoke-WebRequest -Uri "http://localhost:8080/api/agent/publish/$agentId" -Method POST -Headers @{ Authorization = $token } -TimeoutSec 10 -UseBasicParsing
    Write-Host "PUBLISH=$([System.Text.Encoding]::UTF8.GetString($pubRes.RawContentStream.ToArray()))"
} catch {
    Write-Host "PUBLISH ERR: $($_.Exception.Message)"
}

Start-Sleep -Seconds 2

# 查询操作日志列表
$logsRes = Invoke-WebRequest -Uri 'http://localhost:8080/api/operation-log-list?page=1&pageSize=10' -Method GET -Headers @{ Authorization = $token } -TimeoutSec 10 -UseBasicParsing
$logsText = [System.Text.Encoding]::UTF8.GetString($logsRes.RawContentStream.ToArray())
Write-Host "LOGS=$logsText"
