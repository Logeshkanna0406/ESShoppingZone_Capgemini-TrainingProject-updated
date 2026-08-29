package com.eshoppingzone.wallet.service;

import com.eshoppingzone.wallet.dto.*;

import java.util.List;

public interface WalletService {
    WalletDto addMoneyToCustomerWallet(Long customerId, AddMoneyRequest request);
    WalletDto getCustomerWallet(Long customerId);
    PaymentResponse processPayment(PaymentRequest request);
    WalletDto getMerchantWallet(Long merchantId);
    WalletDto withdrawMerchantMoney(Long merchantId, WithdrawRequest request);
    PaymentResponse processRefund(RefundRequest request);
    List<StatementDto> getStatementsByWalletId(Long walletId);
    List<StatementDto> getStatementsByCustomerId(Long customerId);
    List<StatementDto> getStatementsByMerchantId(Long merchantId);
    PaymentResponse settleDelivery(DeliverySettlementRequest request);
}
