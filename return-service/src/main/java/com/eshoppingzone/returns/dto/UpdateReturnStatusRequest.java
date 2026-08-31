package com.eshoppingzone.returns.dto;

import com.eshoppingzone.returns.entity.ReturnStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateReturnStatusRequest {
    @NotNull(message = "Status is required")
    private ReturnStatus status;

    private String adminNotes;
}
