package com.eshoppingzone.wallet.service;

import com.eshoppingzone.wallet.dto.*;
import com.eshoppingzone.wallet.entity.OwnerType;
import com.eshoppingzone.wallet.entity.Statement;
import com.eshoppingzone.wallet.entity.Wallet;
import com.eshoppingzone.wallet.exception.InsufficientBalanceException;
import com.eshoppingzone.wallet.messaging.WalletEventPublisher;
import com.eshoppingzone.wallet.repository.StatementRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.impl.WalletServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private StatementRepository statementRepository;

    @Mock
    private WalletEventPublisher eventPublisher;

    @InjectMocks
    private WalletServiceImpl walletService;

    private Wallet customerWallet;
    private Wallet merchantAWallet;
    private Wallet merchantBWallet;

    @BeforeEach
    void setUp() {
        customerWallet = Wallet.builder()
                .walletId(1L)
                .ownerId(10L)
                .ownerType(OwnerType.CUSTOMER)
                .balance(new BigDecimal("5000.00"))
                .statements(new ArrayList<>())
                .build();

        merchantAWallet = Wallet.builder()
                .walletId(2L)
                .ownerId(101L)
                .ownerType(OwnerType.MERCHANT)
                .balance(new BigDecimal("1000.00"))
                .statements(new ArrayList<>())
                .build();

        merchantBWallet = Wallet.builder()
                .walletId(3L)
                .ownerId(102L)
                .ownerType(OwnerType.MERCHANT)
                .balance(new BigDecimal("2000.00"))
                .statements(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Add Money to Customer Wallet - Success")
    void addMoney_Success() {
        when(walletRepository.findByOwnerIdAndOwnerType(10L, OwnerType.CUSTOMER)).thenReturn(Optional.of(customerWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        AddMoneyRequest req = AddMoneyRequest.builder().amount(new BigDecimal("2000.00")).build();
        WalletDto result = walletService.addMoneyToCustomerWallet(10L, req);

        assertNotNull(result);
        assertEquals(new BigDecimal("7000.00"), result.getBalance());
        verify(statementRepository, times(1)).save(any(Statement.class));
        verify(eventPublisher, times(1)).publishEvent(eq("wallet.topup"), any());
    }

    @Test
    @DisplayName("Process Payment - Debits Customer Wallet")
    void processPayment_MultiMerchant_Success() {
        when(walletRepository.findByOwnerIdAndOwnerType(10L, OwnerType.CUSTOMER)).thenReturn(Optional.of(customerWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .customerId(10L)
                .orderId(501L)
                .totalAmount(new BigDecimal("3500.00"))
                .merchantSettlements(List.of(
                        new MerchantSettlementItem(101L, new BigDecimal("1500.00")),
                        new MerchantSettlementItem(102L, new BigDecimal("2000.00"))
                ))
                .build();

        PaymentResponse response = walletService.processPayment(paymentRequest);

        assertTrue(response.isSuccess());
        assertEquals(new BigDecimal("1500.00"), customerWallet.getBalance()); // 5000 - 3500
        verify(statementRepository, times(1)).save(any(Statement.class));
        verify(eventPublisher, times(1)).publishEvent(eq("payment.success"), any());
    }

    @Test
    @DisplayName("Settle Delivery - Credits Merchants and Delivery Agent")
    void settleDelivery_Success() {
        when(walletRepository.findByOwnerIdAndOwnerType(101L, OwnerType.MERCHANT)).thenReturn(Optional.of(merchantAWallet));
        when(walletRepository.findByOwnerIdAndOwnerType(102L, OwnerType.MERCHANT)).thenReturn(Optional.of(merchantBWallet));
        Wallet deliveryWallet = Wallet.builder().walletId(4L).ownerId(5L).ownerType(OwnerType.DELIVERY_AGENT).balance(BigDecimal.ZERO).build();
        Wallet adminWallet = Wallet.builder().walletId(5L).ownerId(4L).ownerType(OwnerType.ADMIN).balance(BigDecimal.ZERO).build();
        when(walletRepository.findByOwnerIdAndOwnerType(5L, OwnerType.DELIVERY_AGENT)).thenReturn(Optional.of(deliveryWallet));
        when(walletRepository.findByOwnerIdAndOwnerType(4L, OwnerType.ADMIN)).thenReturn(Optional.of(adminWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        DeliverySettlementRequest request = DeliverySettlementRequest.builder()
                .orderId(501L)
                .totalAmount(new BigDecimal("3500.00"))
                .deliveryAgentId(5L)
                .adminId(4L)
                .merchantSettlements(List.of(
                        new MerchantSettlementItem(101L, new BigDecimal("1500.00")),
                        new MerchantSettlementItem(102L, new BigDecimal("2000.00"))
                ))
                .build();

        PaymentResponse response = walletService.settleDelivery(request);

        assertTrue(response.isSuccess());
        assertEquals(new BigDecimal("2350.00"), merchantAWallet.getBalance()); // 1000 + (1500 * 0.90 = 1350)
        assertEquals(new BigDecimal("3800.00"), merchantBWallet.getBalance()); // 2000 + (2000 * 0.90 = 1800)
    }

    @Test
    @DisplayName("Process Payment - Insufficient Balance Throws Exception")
    void processPayment_InsufficientBalance_ThrowsException() {
        when(walletRepository.findByOwnerIdAndOwnerType(10L, OwnerType.CUSTOMER)).thenReturn(Optional.of(customerWallet));

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .customerId(10L)
                .orderId(501L)
                .totalAmount(new BigDecimal("10000.00")) // more than 5000 balance
                .merchantSettlements(List.of(
                        new MerchantSettlementItem(101L, new BigDecimal("10000.00"))
                ))
                .build();

        assertThrows(InsufficientBalanceException.class, () -> walletService.processPayment(paymentRequest));
        assertEquals(new BigDecimal("5000.00"), customerWallet.getBalance()); // Unchanged
    }

    @Test
    @DisplayName("Merchant Withdrawal - Deducts Merchant Balance")
    void merchantWithdrawal_Success() {
        when(walletRepository.findByOwnerIdAndOwnerType(101L, OwnerType.MERCHANT)).thenReturn(Optional.of(merchantAWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        WithdrawRequest req = WithdrawRequest.builder().amount(new BigDecimal("400.00")).build();
        WalletDto result = walletService.withdrawMerchantMoney(101L, req);

        assertNotNull(result);
        assertEquals(new BigDecimal("600.00"), result.getBalance());
        verify(eventPublisher, times(1)).publishEvent(eq("merchant.withdrawal"), any());
    }
}
