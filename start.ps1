# 启动前先释放 8081 端口，避免重复启动失败
$port = 8081
Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue |
    Select-Object -ExpandProperty OwningProcess -Unique |
    ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }

Set-Location $PSScriptRoot
mvn spring-boot:run
