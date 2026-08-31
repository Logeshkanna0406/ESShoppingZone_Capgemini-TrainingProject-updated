package com.eshoppingzone.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewSummaryDto {
    private Long productId;
    private Double averageRating;
    private Long totalReviews;
    private List<ReviewDto> reviews;
}
