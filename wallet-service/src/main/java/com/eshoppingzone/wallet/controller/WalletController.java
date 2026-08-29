package com.eshoppingzone.wallet.controller;

import com.eshoppingzone.wallet.dto.*;
import com.eshoppingzone.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@Tag(name = "Wallets", description = "Customer & Merchant E-Wallet and Settlement APIs")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // 1. Customer wallet endpoints
    @PostMapping("/customer/{customerId}/add-money")
    @Operation(summary = "Add money to Customer Wallet")
    public ResponseEntity<WalletDto> addMoney(@PathVariable Long customerId, @Valid @RequestBody AddMoneyRequest request) {
        return ResponseEntity.ok(walletService.addMoneyToCustomerWallet(customerId, request));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get Customer Wallet and Balance")
    public ResponseEntity<WalletDto> getCustomerWallet(@PathVariable Long customerId) {
        return ResponseEntity.ok(walletService.getCustomerWallet(customerId));
    }

    @GetMapping("/customer/{customerId}/statements")
    @Operation(summary = "Get transaction statements for Customer")
    public ResponseEntity<List<StatementDto>> getCustomerStatements(@PathVariable Long customerId) {
        return ResponseEntity.ok(walletService.getStatementsByCustomerId(customerId));
    }

    // 2. Payment and Settlement endpoints
    @PostMapping("/pay")
    @Operation(summary = "Process wallet payment and multi-merchant split settlement")
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(walletService.processPayment(request));
    }

    @PostMapping("/refund")
    @Operation(summary = "Process compensating refund to customer and adjust merchant credits")
    public ResponseEntity<PaymentResponse> refund(@Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(walletService.processRefund(request));
    }

    // 3. Merchant wallet endpoints
    @GetMapping("/merchant/{merchantId}")
    @Operation(summary = "Get Merchant Wallet and Balance")
    public ResponseEntity<WalletDto> getMerchantWallet(@PathVariable Long merchantId) {
        return ResponseEntity.ok(walletService.getMerchantWallet(merchantId));
    }

    @PostMapping("/merchant/{merchantId}/withdraw")
    @Operation(summary = "Withdraw money from Merchant Wallet")
    public ResponseEntity<WalletDto> withdraw(@PathVariable Long merchantId, @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(walletService.withdrawMerchantMoney(merchantId, request));
    }

    @GetMapping("/merchant/{merchantId}/statements")
    @Operation(summary = "Get transaction statements for Merchant")
    public ResponseEntity<List<StatementDto>> getMerchantStatements(@PathVariable Long merchantId) {
        return ResponseEntity.ok(walletService.getStatementsByMerchantId(merchantId));
    }

    // 4. By Wallet ID
    @GetMapping("/{walletId}/statements")
    @Operation(summary = "Get statements by Wallet ID")
    public ResponseEntity<List<StatementDto>> getStatements(@PathVariable Long walletId) {
        return ResponseEntity.ok(walletService.getStatementsByWalletId(walletId));
    }

    @PostMapping("/settle-delivery")
    @Operation(summary = "Settle 90% Merchant, 5% Delivery Agent, 5% Admin revenue split upon order delivery")
    public ResponseEntity<PaymentResponse> settleDelivery(@Valid @RequestBody DeliverySettlementRequest request) {
        return ResponseEntity.ok(walletService.settleDelivery(request));
    }
}
