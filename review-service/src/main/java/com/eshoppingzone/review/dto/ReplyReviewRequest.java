package com.eshoppingzone.review.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReplyReviewRequest {
    @NotBlank(message = "Reply message cannot be blank")
    private String merchantReply;
}
