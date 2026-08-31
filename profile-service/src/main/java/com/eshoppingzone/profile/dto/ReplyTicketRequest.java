package com.eshoppingzone.profile.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReplyTicketRequest {
    @NotBlank(message = "Response is required")
    private String adminResponse;

    private String status; // RESOLVED, IN_PROGRESS
}
