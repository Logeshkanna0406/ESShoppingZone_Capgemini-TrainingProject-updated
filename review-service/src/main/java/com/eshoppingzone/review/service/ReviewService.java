package com.eshoppingzone.review.service;

import com.eshoppingzone.review.dto.CreateReviewRequest;
import com.eshoppingzone.review.dto.ReplyReviewRequest;
import com.eshoppingzone.review.dto.ReviewDto;
import com.eshoppingzone.review.dto.ReviewSummaryDto;

import java.util.List;

public interface ReviewService {
    ReviewDto addReview(CreateReviewRequest request);
    ReviewSummaryDto getProductReviews(Long productId);
    List<ReviewDto> getCustomerReviews(Long customerId);
    List<ReviewDto> getMerchantReviews(Long merchantId);
    ReviewDto replyToReview(Long reviewId, ReplyReviewRequest request);
    void deleteReview(Long reviewId);
}
