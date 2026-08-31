package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "review-service", url = "${services.review-service.url:http://localhost:8087}")
public interface ReviewWebClient {

    @PostMapping("/api/reviews")
    ApiResponse<ReviewDto> addReview(@RequestBody CreateReviewRequest request);

    @GetMapping("/api/reviews/product/{productId}")
    ApiResponse<ReviewSummaryDto> getProductReviews(@PathVariable("productId") Long productId);

    @GetMapping("/api/reviews/customer/{customerId}")
    ApiResponse<List<ReviewDto>> getCustomerReviews(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/reviews/merchant/{merchantId}")
    ApiResponse<List<ReviewDto>> getReviewsByMerchant(@PathVariable("merchantId") Long merchantId);

    @PostMapping("/api/reviews/{reviewId}/reply")
    ApiResponse<ReviewDto> replyToReview(@PathVariable("reviewId") Long reviewId, @RequestBody ReplyReviewRequest request);

    @DeleteMapping("/api/reviews/{reviewId}")
    ApiResponse<Void> deleteReview(@PathVariable("reviewId") Long reviewId);
}
