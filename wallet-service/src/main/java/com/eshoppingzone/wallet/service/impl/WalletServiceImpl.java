package com.eshoppingzone.wallet.service.impl;

import com.eshoppingzone.wallet.dto.*;
import com.eshoppingzone.wallet.entity.OwnerType;
import com.eshoppingzone.wallet.entity.Statement;
import com.eshoppingzone.wallet.entity.TransactionType;
import com.eshoppingzone.wallet.entity.Wallet;
import com.eshoppingzone.wallet.exception.InsufficientBalanceException;
import com.eshoppingzone.wallet.exception.InvalidRequestException;
import com.eshoppingzone.wallet.exception.ResourceNotFoundException;
import com.eshoppingzone.wallet.messaging.WalletEvent;
import com.eshoppingzone.wallet.messaging.WalletEventPublisher;
import com.eshoppingzone.wallet.repository.StatementRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;
    private final WalletEventPublisher eventPublisher;

    public WalletServiceImpl(WalletRepository walletRepository,
                             StatementRepository statementRepository,
                             WalletEventPublisher eventPublisher) {
        this.walletRepository = walletRepository;
        this.statementRepository = statementRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public WalletDto addMoneyToCustomerWallet(Long customerId, AddMoneyRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Amount must be positive");
        }

        Wallet wallet = getOrCreateWallet(customerId, OwnerType.CUSTOMER);
        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        Wallet savedWallet = walletRepository.save(wallet);

        Statement statement = Statement.builder()
                .walletId(savedWallet.getWalletId())
                .transactionType(TransactionType.WALLET_TOPUP)
                .amount(request.getAmount())
                .dateTime(LocalDateTime.now())
                .transactionRemarks("Added money to customer wallet")
                .wallet(savedWallet)
                .build();
        statementRepository.save(statement);

        // Publish event
        eventPublisher.publishEvent("wallet.topup", WalletEvent.builder()
                .eventType("WALLET_TOPUP")
                .ownerId(customerId)
                .ownerType("CUSTOMER")
                .amount(request.getAmount())
                .description("Customer wallet topped up by ₹" + request.getAmount())
                .build());

        return mapToDto(savedWallet);
    }

    @Override
    @Transactional
    public WalletDto getCustomerWallet(Long customerId) {
        List<Wallet> wallets = walletRepository.findByOwnerId(customerId);
        if (!wallets.isEmpty()) {
            Wallet wallet = wallets.stream()
                    .filter(w -> w.getBalance().compareTo(BigDecimal.ZERO) > 0)
                    .findFirst()
                    .orElse(wallets.get(0));
            return mapToDto(wallet);
        }
        Wallet wallet = getOrCreateWallet(customerId, OwnerType.CUSTOMER);
        return mapToDto(wallet);
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Wallet customerWallet = getOrCreateWallet(request.getCustomerId(), OwnerType.CUSTOMER);

        if (customerWallet.getBalance().compareTo(request.getTotalAmount()) < 0) {
            eventPublisher.publishEvent("payment.failed", WalletEvent.builder()
                    .eventType("PAYMENT_FAILED")
                    .ownerId(request.getCustomerId())
                    .ownerType("CUSTOMER")
                    .orderId(request.getOrderId())
                    .amount(request.getTotalAmount())
                    .description("Payment failed due to insufficient funds")
                    .build());

            throw new InsufficientBalanceException("Insufficient balance in customer wallet. Required: ₹" 
                    + request.getTotalAmount() + ", Available: ₹" + customerWallet.getBalance());
        }

        // 1. Debit customer wallet (Funds held for order delivery settlement)
        customerWallet.setBalance(customerWallet.getBalance().subtract(request.getTotalAmount()));
        walletRepository.save(customerWallet);

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        Statement customerStatement = Statement.builder()
                .walletId(customerWallet.getWalletId())
                .transactionType(TransactionType.ORDER_PAYMENT)
                .amount(request.getTotalAmount())
                .dateTime(LocalDateTime.now())
                .orderId(request.getOrderId())
                .transactionRemarks("Payment for Order #" + request.getOrderId() + " (" + transactionId + ")")
                .wallet(customerWallet)
                .build();
        statementRepository.save(customerStatement);

        // 2. Publish payment success event
        eventPublisher.publishEvent("payment.success", WalletEvent.builder()
                .eventType("PAYMENT_SUCCESS")
                .ownerId(request.getCustomerId())
                .ownerType("CUSTOMER")
                .orderId(request.getOrderId())
                .amount(request.getTotalAmount())
                .description("Payment of ₹" + request.getTotalAmount() + " successfully completed for Order #" + request.getOrderId())
                .build());

        return PaymentResponse.builder()
                .success(true)
                .transactionId(transactionId)
                .orderId(request.getOrderId())
                .amountPaid(request.getTotalAmount())
                .remainingCustomerBalance(customerWallet.getBalance())
                .message("Payment of ₹" + request.getTotalAmount() + " completed successfully.")
                .build();
    }

    @Override
    @Transactional
    public WalletDto getMerchantWallet(Long merchantId) {
        Wallet wallet = getOrCreateWallet(merchantId, OwnerType.MERCHANT);
        return mapToDto(wallet);
    }

    @Override
    @Transactional
    public WalletDto withdrawMerchantMoney(Long merchantId, WithdrawRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Withdrawal amount must be positive");
        }

        Wallet wallet = getOrCreateWallet(merchantId, OwnerType.MERCHANT);

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient merchant balance. Available: ₹" 
                    + wallet.getBalance() + ", Requested: ₹" + request.getAmount());
        }

        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        Wallet saved = walletRepository.save(wallet);

        Statement statement = Statement.builder()
                .walletId(saved.getWalletId())
                .transactionType(TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .dateTime(LocalDateTime.now())
                .transactionRemarks("Merchant withdrawal to bank account")
                .wallet(saved)
                .build();
        statementRepository.save(statement);

        eventPublisher.publishEvent("merchant.withdrawal", WalletEvent.builder()
                .eventType("MERCHANT_WITHDRAWAL")
                .ownerId(merchantId)
                .ownerType("MERCHANT")
                .amount(request.getAmount())
                .description("Merchant withdrew ₹" + request.getAmount())
                .build());

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public PaymentResponse processRefund(RefundRequest request) {
        // 1. Credit customer wallet
        Wallet customerWallet = getOrCreateWallet(request.getCustomerId(), OwnerType.CUSTOMER);
        customerWallet.setBalance(customerWallet.getBalance().add(request.getRefundAmount()));
        walletRepository.save(customerWallet);

        Statement refundStatement = Statement.builder()
                .walletId(customerWallet.getWalletId())
                .transactionType(TransactionType.REFUND)
                .amount(request.getRefundAmount())
                .dateTime(LocalDateTime.now())
                .orderId(request.getOrderId())
                .transactionRemarks("Refund for Order #" + request.getOrderId() + " (" + request.getReason() + ")")
                .wallet(customerWallet)
                .build();
        statementRepository.save(refundStatement);

        // 2. Revert merchant balances
        if (request.getMerchantReversions() != null) {
            for (MerchantSettlementItem item : request.getMerchantReversions()) {
                Wallet merchantWallet = getOrCreateWallet(item.getMerchantId(), OwnerType.MERCHANT);
                if (merchantWallet.getBalance().compareTo(item.getAmount()) >= 0) {
                    merchantWallet.setBalance(merchantWallet.getBalance().subtract(item.getAmount()));
                } else {
                    merchantWallet.setBalance(BigDecimal.ZERO);
                }
                walletRepository.save(merchantWallet);

                Statement mStatement = Statement.builder()
                        .walletId(merchantWallet.getWalletId())
                        .transactionType(TransactionType.REFUND)
                        .amount(item.getAmount())
                        .dateTime(LocalDateTime.now())
                        .orderId(request.getOrderId())
                        .transactionRemarks("Refund deduction for canceled Order #" + request.getOrderId())
                        .wallet(merchantWallet)
                        .build();
                statementRepository.save(mStatement);
            }
        }

        // 3. Publish refund event
        eventPublisher.publishEvent("wallet.refund", WalletEvent.builder()
                .eventType("REFUND")
                .ownerId(request.getCustomerId())
                .ownerType("CUSTOMER")
                .orderId(request.getOrderId())
                .amount(request.getRefundAmount())
                .description("Refund of ₹" + request.getRefundAmount() + " processed for Order #" + request.getOrderId())
                .build());

        return PaymentResponse.builder()
                .success(true)
                .transactionId("REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .orderId(request.getOrderId())
                .amountPaid(request.getRefundAmount())
                .remainingCustomerBalance(customerWallet.getBalance())
                .message("Refund of ₹" + request.getRefundAmount() + " processed successfully.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatementDto> getStatementsByWalletId(Long walletId) {
        return statementRepository.findByWalletIdOrderByDateTimeDesc(walletId).stream()
                .map(this::mapToStatementDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<StatementDto> getStatementsByCustomerId(Long customerId) {
        List<Wallet> wallets = walletRepository.findByOwnerId(customerId);
        if (wallets.isEmpty()) {
            Wallet wallet = getOrCreateWallet(customerId, OwnerType.CUSTOMER);
            return getStatementsByWalletId(wallet.getWalletId());
        }
        return wallets.stream()
                .flatMap(w -> statementRepository.findByWalletIdOrderByDateTimeDesc(w.getWalletId()).stream())
                .sorted((s1, s2) -> s2.getDateTime().compareTo(s1.getDateTime()))
                .map(this::mapToStatementDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<StatementDto> getStatementsByMerchantId(Long merchantId) {
        Wallet wallet = getOrCreateWallet(merchantId, OwnerType.MERCHANT);
        return getStatementsByWalletId(wallet.getWalletId());
    }

    @Override
    @Transactional
    public PaymentResponse settleDelivery(DeliverySettlementRequest request) {
        BigDecimal totalOrderAmount = request.getTotalAmount();
        Long deliveryAgentId = request.getDeliveryAgentId() != null ? request.getDeliveryAgentId() : 5L;
        Long adminId = request.getAdminId() != null ? request.getAdminId() : 4L;

        // 1. Credit 90% to Merchants (split by item shares)
        if (request.getMerchantSettlements() != null && !request.getMerchantSettlements().isEmpty()) {
            for (MerchantSettlementItem item : request.getMerchantSettlements()) {
                BigDecimal merchantShare = item.getAmount().multiply(new BigDecimal("0.90")).setScale(2, java.math.RoundingMode.HALF_UP);
                Wallet merchantWallet = getOrCreateWallet(item.getMerchantId(), OwnerType.MERCHANT);
                merchantWallet.setBalance(merchantWallet.getBalance().add(merchantShare));
                walletRepository.save(merchantWallet);

                Statement mStatement = Statement.builder()
                        .walletId(merchantWallet.getWalletId())
                        .transactionType(TransactionType.SALE_CREDIT)
                        .amount(merchantShare)
                        .dateTime(LocalDateTime.now())
                        .orderId(request.getOrderId())
                        .transactionRemarks("Delivered Order #" + request.getOrderId() + " (90% Merchant Revenue)")
                        .wallet(merchantWallet)
                        .build();
                statementRepository.save(mStatement);
            }
        }

        // 2. Credit 5% to Delivery Agent
        BigDecimal deliveryShare = totalOrderAmount.multiply(new BigDecimal("0.05")).setScale(2, java.math.RoundingMode.HALF_UP);
        Wallet deliveryWallet = getOrCreateWallet(deliveryAgentId, OwnerType.DELIVERY_AGENT);
        deliveryWallet.setBalance(deliveryWallet.getBalance().add(deliveryShare));
        walletRepository.save(deliveryWallet);

        Statement dStatement = Statement.builder()
                .walletId(deliveryWallet.getWalletId())
                .transactionType(TransactionType.DELIVERY_COMMISSION)
                .amount(deliveryShare)
                .dateTime(LocalDateTime.now())
                .orderId(request.getOrderId())
                .transactionRemarks("Delivery Commission for Order #" + request.getOrderId() + " (5% Delivery Share)")
                .wallet(deliveryWallet)
                .build();
        statementRepository.save(dStatement);

        // 3. Credit 5% to Admin
        BigDecimal adminShare = totalOrderAmount.multiply(new BigDecimal("0.05")).setScale(2, java.math.RoundingMode.HALF_UP);
        Wallet adminWallet = getOrCreateWallet(adminId, OwnerType.ADMIN);
        adminWallet.setBalance(adminWallet.getBalance().add(adminShare));
        walletRepository.save(adminWallet);

        Statement aStatement = Statement.builder()
                .walletId(adminWallet.getWalletId())
                .transactionType(TransactionType.ADMIN_PLATFORM_FEE)
                .amount(adminShare)
                .dateTime(LocalDateTime.now())
                .orderId(request.getOrderId())
                .transactionRemarks("Platform Fee for Order #" + request.getOrderId() + " (5% Admin Share)")
                .wallet(adminWallet)
                .build();
        statementRepository.save(aStatement);

        // Publish event
        eventPublisher.publishEvent("order.delivered.settled", WalletEvent.builder()
                .eventType("DELIVERY_SETTLED")
                .orderId(request.getOrderId())
                .amount(totalOrderAmount)
                .description("Order #" + request.getOrderId() + " delivered: Merchant (90%), Delivery Agent (5%), Admin (5%)")
                .build());

        return PaymentResponse.builder()
                .success(true)
                .orderId(request.getOrderId())
                .amountPaid(totalOrderAmount)
                .message("90% Merchant / 5% Delivery / 5% Admin settlement completed successfully.")
                .build();
    }

    private Wallet getOrCreateWallet(Long ownerId, OwnerType ownerType) {
        return walletRepository.findByOwnerIdAndOwnerType(ownerId, ownerType)
                .orElseGet(() -> {
                    Wallet newWallet = Wallet.builder()
                            .ownerId(ownerId)
                            .ownerType(ownerType)
                            .balance(BigDecimal.ZERO)
                            .statements(new ArrayList<>())
                            .build();
                    return walletRepository.save(newWallet);
                });
    }

    private WalletDto mapToDto(Wallet wallet) {
        List<StatementDto> statementDtos = statementRepository.findByWalletIdOrderByDateTimeDesc(wallet.getWalletId()).stream()
                .map(this::mapToStatementDto)
                .collect(Collectors.toList());

        return WalletDto.builder()
                .walletId(wallet.getWalletId())
                .ownerId(wallet.getOwnerId())
                .ownerType(wallet.getOwnerType())
                .balance(wallet.getBalance())
                .statements(statementDtos)
                .build();
    }

    private StatementDto mapToStatementDto(Statement statement) {
        return StatementDto.builder()
                .statementId(statement.getStatementId())
                .walletId(statement.getWalletId())
                .transactionType(statement.getTransactionType())
                .amount(statement.getAmount())
                .dateTime(statement.getDateTime())
                .orderId(statement.getOrderId())
                .transactionRemarks(statement.getTransactionRemarks())
                .build();
    }
}
