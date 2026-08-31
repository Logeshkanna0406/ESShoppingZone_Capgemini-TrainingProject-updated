$baseDir = "d:\Ezshoppingmicroservices"
$services = @(
    "profile-service",
    "product-service",
    "cart-service",
    "wallet-service",
    "order-service",
    "notification-service",
    "review-service",
    "wishlist-service",
    "coupon-service",
    "return-service",
    "analytics-service",
    "api-gateway",
    "website-controller"
)

foreach ($s in $services) {
    Write-Host "Launching $s..." -ForegroundColor Cyan
    Start-Process -FilePath "java" -ArgumentList "-jar", "$baseDir\$s\target\$s-1.0.0.jar" -WorkingDirectory "$baseDir\$s"
    Start-Sleep -Seconds 3
}

Write-Host "All remaining services launched!" -ForegroundColor Green
