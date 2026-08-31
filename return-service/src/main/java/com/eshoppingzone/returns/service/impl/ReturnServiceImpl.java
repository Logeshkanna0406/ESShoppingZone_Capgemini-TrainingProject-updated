package com.eshoppingzone.returns.service.impl;

import com.eshoppingzone.returns.client.WalletServiceClient;
import com.eshoppingzone.returns.dto.CreateReturnRequest;
import com.eshoppingzone.returns.dto.RefundRequest;
import com.eshoppingzone.returns.dto.ReturnRequestDto;
import com.eshoppingzone.returns.dto.UpdateReturnStatusRequest;
import com.eshoppingzone.returns.entity.ReturnRequest;
import com.eshoppingzone.returns.entity.ReturnStatus;
import com.eshoppingzone.returns.repository.ReturnRepository;
import com.eshoppingzone.returns.service.ReturnService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReturnServiceImpl implements ReturnService {

    private final ReturnRepository returnRepository;
    private final WalletServiceClient walletServiceClient;
    private final com.eshoppingzone.returns.client.OrderServiceClient orderServiceClient;

    @Override
    @Transactional
    public ReturnRequestDto createReturnRequest(CreateReturnRequest request) {
        if (returnRepository.existsByOrderId(request.getOrderId())) {
            throw new RuntimeException("A return request has already been submitted for order #" + request.getOrderId());
        }

        ReturnRequest returnRequest = ReturnRequest.builder()
                .orderId(request.getOrderId())
                .customerId(request.getCustomerId())
                .reason(request.getReason())
                .comments(request.getComments())
                .refundAmount(request.getRefundAmount())
                .status(ReturnStatus.REQUESTED)
                .build();

        ReturnRequest saved = returnRepository.save(returnRequest);

        // Update order status in order-service to RETURN_REQUESTED
        try {
            orderServiceClient.updateOrderStatus(saved.getOrderId(),
                    com.eshoppingzone.returns.dto.OrderStatusUpdateRequest.builder()
                            .orderStatus("RETURN_REQUESTED")
                            .build());
        } catch (Exception ex) {
            log.warn("Failed to sync order status to RETURN_REQUESTED for order #{}: {}", saved.getOrderId(), ex.getMessage());
        }

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReturnRequestDto getReturnById(Long id) {
        ReturnRequest returnRequest = returnRepository.findById(id)
                .orElseThrow(() -> new com.eshoppingzone.returns.exception.ResourceNotFoundException("Return request not found with id: " + id));
        return mapToDto(returnRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReturnRequestDto> getCustomerReturns(Long customerId) {
        return returnRepository.findByCustomerIdOrderByRequestedAtDesc(customerId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReturnRequestDto> getAllReturns() {
        return returnRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReturnRequestDto updateReturnStatus(Long id, UpdateReturnStatusRequest request) {
        ReturnRequest returnRequest = returnRepository.findById(id)
                .orElseThrow(() -> new com.eshoppingzone.returns.exception.ResourceNotFoundException("Return request not found with id: " + id));

        returnRequest.setStatus(request.getStatus());
        if (request.getAdminNotes() != null) {
            returnRequest.setAdminNotes(request.getAdminNotes());
        }

        // If Approved, trigger wallet refund automatically and update order status to RETURNED
        if (request.getStatus() == ReturnStatus.APPROVED || request.getStatus() == ReturnStatus.REFUNDED) {
            try {
                java.util.List<com.eshoppingzone.returns.dto.MerchantSettlementItem> reversions = new java.util.ArrayList<>();
                try {
                    com.eshoppingzone.returns.dto.OrderDto order = orderServiceClient.getOrderById(returnRequest.getOrderId());
                    if (order != null && order.getItems() != null) {
                        java.util.Map<Long, java.math.BigDecimal> merchantTotals = new java.util.HashMap<>();
                        for (com.eshoppingzone.returns.dto.OrderItemDto item : order.getItems()) {
                            if (item.getMerchantId() != null && item.getSubtotal() != null) {
                                java.math.BigDecimal merchantShare = item.getSubtotal().multiply(new java.math.BigDecimal("0.90")).setScale(2, java.math.RoundingMode.HALF_UP);
                                merchantTotals.merge(item.getMerchantId(), merchantShare, java.math.BigDecimal::add);
                            }
                        }
                        merchantTotals.forEach((mId, amt) -> reversions.add(new com.eshoppingzone.returns.dto.MerchantSettlementItem(mId, amt)));
                    }
                } catch (Exception ex) {
                    log.warn("Could not fetch order items for merchant reversion: {}", ex.getMessage());
                }

                RefundRequest refund = RefundRequest.builder()
                        .orderId(returnRequest.getOrderId())
                        .customerId(returnRequest.getCustomerId())
                        .refundAmount(returnRequest.getRefundAmount())
                        .merchantReversions(reversions)
                        .reason("Return Approved: " + returnRequest.getReason())
                        .build();

                walletServiceClient.processRefund(refund);
                returnRequest.setStatus(ReturnStatus.REFUNDED);
                log.info("Auto-refund issued for return request #{}: Credited ₹{} to customer #{}, debited merchants {}", returnRequest.getId(), returnRequest.getRefundAmount(), returnRequest.getCustomerId(), reversions);

                // Update order status in order-service to RETURNED
                try {
                    orderServiceClient.updateOrderStatus(returnRequest.getOrderId(),
                            com.eshoppingzone.returns.dto.OrderStatusUpdateRequest.builder()
                                    .orderStatus("RETURNED")
                                    .build());
                } catch (Exception ex) {
                    log.warn("Failed to sync order status to RETURNED for order #{}: {}", returnRequest.getOrderId(), ex.getMessage());
                }
            } catch (Exception e) {
                log.error("Failed to auto-refund for return request #{}: {}", returnRequest.getId(), e.getMessage(), e);
            }
        }

        ReturnRequest saved = returnRepository.save(returnRequest);
        return mapToDto(saved);
    }

    private ReturnRequestDto mapToDto(ReturnRequest req) {
        return ReturnRequestDto.builder()
                .id(req.getId())
                .orderId(req.getOrderId())
                .customerId(req.getCustomerId())
                .reason(req.getReason())
                .comments(req.getComments())
                .refundAmount(req.getRefundAmount())
                .status(req.getStatus())
                .adminNotes(req.getAdminNotes())
                .requestedAt(req.getRequestedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }
}
