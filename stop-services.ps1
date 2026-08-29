# Stop all EShoppingZone Microservices

$ports = @(8080, 8081, 8082, 8083, 8084, 8085, 8086)

foreach ($port in $ports) {
    $pids = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique
    if ($pids) {
        foreach ($p in $pids) {
            Write-Host "Stopping process $p listening on port $port..." -ForegroundColor Yellow
            Stop-Process -Id $p -Force -ErrorAction SilentlyContinue
        }
    }
}
Write-Host "All EShoppingZone services stopped." -ForegroundColor Green
