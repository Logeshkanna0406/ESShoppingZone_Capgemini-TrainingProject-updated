package com.eshoppingzone.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignDeliveryAgentRequest {

    @NotNull(message = "Delivery agent ID is required")
    private Long deliveryAgentId;
}
