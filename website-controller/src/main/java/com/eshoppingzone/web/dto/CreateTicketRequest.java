package com.eshoppingzone.web.dto;

import lombok.Data;

@Data
public class CreateTicketRequest {
    private Long customerId;
    private String customerEmail;
    private String subject;
    private String message;
}
