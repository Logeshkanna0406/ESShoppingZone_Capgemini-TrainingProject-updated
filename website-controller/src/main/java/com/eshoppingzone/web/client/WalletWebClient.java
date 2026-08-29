package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "wallet-service-client", url = "${services.wallet-service.url:http://localhost:8085}")
public interface WalletWebClient {

    @PostMapping("/api/wallets/customer/{customerId}/add-money")
    WalletDto addMoney(@PathVariable("customerId") Long customerId, @RequestBody AddMoneyRequestDto request);

    @GetMapping("/api/wallets/customer/{customerId}")
    WalletDto getCustomerWallet(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/wallets/customer/{customerId}/statements")
    List<StatementDto> getCustomerStatements(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/wallets/merchant/{merchantId}")
    WalletDto getMerchantWallet(@PathVariable("merchantId") Long merchantId);

    @PostMapping("/api/wallets/merchant/{merchantId}/withdraw")
    WalletDto withdrawMerchantMoney(@PathVariable("merchantId") Long merchantId, @RequestBody WithdrawRequestDto request);

    @GetMapping("/api/wallets/merchant/{merchantId}/statements")
    List<StatementDto> getMerchantStatements(@PathVariable("merchantId") Long merchantId);

    @GetMapping("/api/wallets/{walletId}/statements")
    List<StatementDto> getStatementsByWalletId(@PathVariable("walletId") Long walletId);
}
