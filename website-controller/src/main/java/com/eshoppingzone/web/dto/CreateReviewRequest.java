package com.eshoppingzone.web.dto;

import lombok.Data;

@Data
public class CreateReviewRequest {
    private Long productId;
    private Long merchantId;
    private String productTitle;
    private Long customerId;
    private String customerName;
    private Integer rating;
    private String comment;
}
