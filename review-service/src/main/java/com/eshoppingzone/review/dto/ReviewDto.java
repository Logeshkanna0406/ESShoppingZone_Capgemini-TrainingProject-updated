package com.eshoppingzone.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDto {
    private Long id;
    private Long productId;
    private Long merchantId;
    private String productTitle;
    private Long customerId;
    private String customerName;
    private Integer rating;
    private String comment;
    private String merchantReply;
    private LocalDateTime createdAt;
}
