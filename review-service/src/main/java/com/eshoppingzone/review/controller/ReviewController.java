package com.eshoppingzone.review.controller;

import com.eshoppingzone.review.dto.*;
import com.eshoppingzone.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Review and Rating Management APIs")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Add or update a review")
    public ResponseEntity<ApiResponse<ReviewDto>> addReview(@Valid @RequestBody CreateReviewRequest request) {
        ReviewDto review = reviewService.addReview(request);
        return new ResponseEntity<>(ApiResponse.ok("Review submitted successfully", review), HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get reviews and average rating for a product")
    public ResponseEntity<ApiResponse<ReviewSummaryDto>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getProductReviews(productId)));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all reviews by customer")
    public ResponseEntity<ApiResponse<List<ReviewDto>>> getCustomerReviews(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getCustomerReviews(customerId)));
    }

    @GetMapping("/merchant/{merchantId}")
    @Operation(summary = "Get all reviews for products of a merchant")
    public ResponseEntity<ApiResponse<List<ReviewDto>>> getMerchantReviews(@PathVariable Long merchantId) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getMerchantReviews(merchantId)));
    }

    @PostMapping("/{reviewId}/reply")
    @Operation(summary = "Merchant replies to a customer review")
    public ResponseEntity<ApiResponse<ReviewDto>> replyToReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReplyReviewRequest request) {
        ReviewDto review = reviewService.replyToReview(reviewId, request);
        return ResponseEntity.ok(ApiResponse.ok("Reply posted successfully", review));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.ok("Review deleted successfully", null));
    }
}
