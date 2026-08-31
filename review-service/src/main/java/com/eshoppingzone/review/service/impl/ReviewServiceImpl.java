package com.eshoppingzone.review.service.impl;

import com.eshoppingzone.review.dto.CreateReviewRequest;
import com.eshoppingzone.review.dto.ReplyReviewRequest;
import com.eshoppingzone.review.dto.ReviewDto;
import com.eshoppingzone.review.dto.ReviewSummaryDto;
import com.eshoppingzone.review.entity.Review;
import com.eshoppingzone.review.repository.ReviewRepository;
import com.eshoppingzone.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Override
    @Transactional
    public ReviewDto addReview(CreateReviewRequest request) {
        Review review = reviewRepository.findByProductIdAndCustomerId(request.getProductId(), request.getCustomerId())
                .orElse(Review.builder()
                        .productId(request.getProductId())
                        .customerId(request.getCustomerId())
                        .build());

        if (request.getMerchantId() != null) {
            review.setMerchantId(request.getMerchantId());
        }
        if (request.getProductTitle() != null) {
            review.setProductTitle(request.getProductTitle());
        }
        review.setCustomerName(request.getCustomerName() != null ? request.getCustomerName() : "Verified Customer");
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review saved = reviewRepository.save(review);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewSummaryDto getProductReviews(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        Double avg = reviewRepository.findAverageRatingByProductId(productId);
        Long count = reviewRepository.countByProductId(productId);

        List<ReviewDto> dtoList = reviews.stream().map(this::mapToDto).collect(Collectors.toList());

        return ReviewSummaryDto.builder()
                .productId(productId)
                .averageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0)
                .totalReviews(count != null ? count : 0L)
                .reviews(dtoList)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getCustomerReviews(Long customerId) {
        return reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getMerchantReviews(Long merchantId) {
        return reviewRepository.findByMerchantIdOrderByCreatedAtDesc(merchantId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReviewDto replyToReview(Long reviewId, ReplyReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new com.eshoppingzone.review.exception.ResourceNotFoundException("Review not found with id: " + reviewId));
        review.setMerchantReply(request.getMerchantReply());
        Review saved = reviewRepository.save(review);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new com.eshoppingzone.review.exception.ResourceNotFoundException("Review not found with id: " + reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .productId(review.getProductId())
                .merchantId(review.getMerchantId())
                .productTitle(review.getProductTitle())
                .customerId(review.getCustomerId())
                .customerName(review.getCustomerName())
                .rating(review.getRating())
                .comment(review.getComment())
                .merchantReply(review.getMerchantReply())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
