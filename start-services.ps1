# Start all 15 EShoppingZone Microservices

$env:PATH = "$env:USERPROFILE\maven\bin;$env:PATH"
$baseDir = "d:\Ezshoppingmicroservices"

Write-Host "====================================================" -ForegroundColor Cyan
Write-Host " Starting EShoppingZone 15-Microservices Ecosystem " -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

$services = @(
    @{ Name = "discovery-service"; Port = 8761; Jar = "$baseDir\discovery-service\target\discovery-service-1.0.0.jar"; Delay = 6 },
    @{ Name = "config-server"; Port = 8888; Jar = "$baseDir\config-server\target\config-server-1.0.0.jar"; Delay = 4 },
    @{ Name = "profile-service"; Port = 8081; Jar = "$baseDir\profile-service\target\profile-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "product-service"; Port = 8082; Jar = "$baseDir\product-service\target\product-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "cart-service"; Port = 8083; Jar = "$baseDir\cart-service\target\cart-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "wallet-service"; Port = 8085; Jar = "$baseDir\wallet-service\target\wallet-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "order-service"; Port = 8084; Jar = "$baseDir\order-service\target\order-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "notification-service"; Port = 8086; Jar = "$baseDir\notification-service\target\notification-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "review-service"; Port = 8087; Jar = "$baseDir\review-service\target\review-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "wishlist-service"; Port = 8088; Jar = "$baseDir\wishlist-service\target\wishlist-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "coupon-service"; Port = 8089; Jar = "$baseDir\coupon-service\target\coupon-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "return-service"; Port = 8090; Jar = "$baseDir\return-service\target\return-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "analytics-service"; Port = 8091; Jar = "$baseDir\analytics-service\target\analytics-service-1.0.0.jar"; Delay = 3 },
    @{ Name = "api-gateway"; Port = 8080; Jar = "$baseDir\api-gateway\target\api-gateway-1.0.0.jar"; Delay = 4 },
    @{ Name = "website-controller"; Port = 8000; Jar = "$baseDir\website-controller\target\website-controller-1.0.0.jar"; Delay = 3 }
)

foreach ($svc in $services) {
    Write-Host "Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    Start-Process -FilePath "java" -ArgumentList "-jar", $svc.Jar -WorkingDirectory "$baseDir\$($svc.Name)" -WindowStyle Hidden
    Start-Sleep -Seconds $svc.Delay
}

Write-Host "`nAll 15 microservices launched successfully!" -ForegroundColor Green
Write-Host "Eureka Dashboard: http://localhost:8761" -ForegroundColor Cyan
Write-Host "API Gateway:      http://localhost:8080" -ForegroundColor Cyan
Write-Host "Web Application:  http://localhost:8000" -ForegroundColor Cyan
