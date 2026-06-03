param(
    [string]$ServerIp = $env:SERVER_PUBLIC_IP,
    [int]$LocalPort = 18081,
    [int]$RemotePort = 8081,
    [string]$User = "root",
    [string]$KeyPath = "$env:USERPROFILE\.ssh\snowlit_server_deploy"
)

[Console]::InputEncoding = [System.Text.Encoding]::UTF8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

if ([string]::IsNullOrWhiteSpace($ServerIp)) {
    $ServerIp = Read-Host "请输入服务器公网 IP"
}

if ([string]::IsNullOrWhiteSpace($ServerIp)) {
    Write-Host "[ERROR] 服务器公网 IP 不能为空。"
    exit 1
}

if (-not (Test-Path -LiteralPath $KeyPath)) {
    Write-Host "[ERROR] SSH 密钥不存在：$KeyPath"
    exit 1
}

$ssh = (Get-Command ssh.exe -ErrorAction SilentlyContinue).Source
if ([string]::IsNullOrWhiteSpace($ssh)) {
    Write-Host "[ERROR] 未找到 ssh.exe。请确认 Windows OpenSSH Client 已安装。"
    exit 1
}

$adminUrl = "http://127.0.0.1:$LocalPort/admin/login"
$target = "$User@$ServerIp"

Write-Host ""
Write-Host "Snowlit 管理端 SSH 隧道"
Write-Host "本机访问：$adminUrl"
Write-Host "远端映射：127.0.0.1:$RemotePort"
Write-Host "SSH 目标：$User@<server>"
Write-Host ""
Write-Host "保持此窗口打开。按 Ctrl+C 关闭隧道。"
Write-Host ""

Start-Process $adminUrl | Out-Null

& $ssh `
    -i $KeyPath `
    -N `
    -L "$LocalPort`:127.0.0.1`:$RemotePort" `
    -o "ExitOnForwardFailure=yes" `
    -o "ServerAliveInterval=30" `
    -o "ServerAliveCountMax=3" `
    $target

$exitCode = $LASTEXITCODE
Write-Host ""
Write-Host "SSH 隧道已退出，退出码：$exitCode"
exit $exitCode
