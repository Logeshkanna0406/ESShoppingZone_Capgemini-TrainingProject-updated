package com.eshoppingzone.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "wallet-service", url = "${services.wallet-service.url:http://localhost:8085}")
public interface WalletServiceClient {

    @PostMapping("/api/wallets/pay")
    OrderClientDtos.PaymentResponseDto pay(@RequestBody OrderClientDtos.PaymentRequestDto request);

    @PostMapping("/api/wallets/refund")
    OrderClientDtos.PaymentResponseDto refund(@RequestBody OrderClientDtos.RefundRequestDto request);

    @PostMapping("/api/wallets/settle-delivery")
    OrderClientDtos.PaymentResponseDto settleDelivery(@RequestBody OrderClientDtos.DeliverySettlementRequestDto request);
}
