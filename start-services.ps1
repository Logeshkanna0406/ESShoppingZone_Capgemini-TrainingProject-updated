# Start all 7 EShoppingZone Microservices

$env:PATH = "$env:USERPROFILE\maven\bin;$env:PATH"
$baseDir = "d:\Ezshoppingmicroservices"

Write-Host "====================================================" -ForegroundColor Cyan
Write-Host " Starting EShoppingZone Microservices Ecosystem...   " -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

$services = @(
    @{ Name = "profile-service"; Port = 8081; Jar = "$baseDir\profile-service\target\profile-service-1.0.0.jar" },
    @{ Name = "product-service"; Port = 8082; Jar = "$baseDir\product-service\target\product-service-1.0.0.jar" },
    @{ Name = "cart-service"; Port = 8083; Jar = "$baseDir\cart-service\target\cart-service-1.0.0.jar" },
    @{ Name = "wallet-service"; Port = 8085; Jar = "$baseDir\wallet-service\target\wallet-service-1.0.0.jar" },
    @{ Name = "order-service"; Port = 8084; Jar = "$baseDir\order-service\target\order-service-1.0.0.jar" },
    @{ Name = "notification-service"; Port = 8086; Jar = "$baseDir\notification-service\target\notification-service-1.0.0.jar" },
    @{ Name = "website-controller"; Port = 8080; Jar = "$baseDir\website-controller\target\website-controller-1.0.0.jar" }
)

foreach ($svc in $services) {
    Write-Host "Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    Start-Process -FilePath "java" -ArgumentList "-jar", $svc.Jar -WorkingDirectory "$baseDir\$($svc.Name)" -WindowStyle Hidden
    Start-Sleep -Seconds 3
}

Write-Host "`nAll 7 microservices launched successfully!" -ForegroundColor Green
Write-Host "Open Website: http://localhost:8080" -ForegroundColor Cyan
