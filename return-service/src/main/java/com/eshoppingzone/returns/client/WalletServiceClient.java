package com.eshoppingzone.returns.client;

import com.eshoppingzone.returns.dto.PaymentResponse;
import com.eshoppingzone.returns.dto.RefundRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "wallet-service", url = "${services.wallet-service.url:http://localhost:8085}")
public interface WalletServiceClient {
    @PostMapping("/api/wallets/refund")
    PaymentResponse processRefund(@RequestBody RefundRequest request);
}
