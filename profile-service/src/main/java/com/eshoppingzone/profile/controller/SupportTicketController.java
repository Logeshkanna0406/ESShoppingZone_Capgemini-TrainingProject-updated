package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.ApiResponse;
import com.eshoppingzone.profile.dto.CreateTicketRequest;
import com.eshoppingzone.profile.dto.ReplyTicketRequest;
import com.eshoppingzone.profile.dto.SupportTicketDto;
import com.eshoppingzone.profile.service.SupportTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support/tickets")
@RequiredArgsConstructor
@Tag(name = "Support & Grievances", description = "Customer Feedback & Grievance Tickets APIs")
public class SupportTicketController {

    private final SupportTicketService supportTicketService;

    @PostMapping
    @Operation(summary = "Submit a customer support or grievance ticket")
    public ResponseEntity<ApiResponse<SupportTicketDto>> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        SupportTicketDto ticket = supportTicketService.createTicket(request);
        return new ResponseEntity<>(ApiResponse.ok("Ticket submitted successfully", ticket), HttpStatus.CREATED);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get customer support tickets")
    public ResponseEntity<ApiResponse<List<SupportTicketDto>>> getCustomerTickets(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok("Customer tickets fetched successfully", supportTicketService.getCustomerTickets(customerId)));
    }

    @GetMapping
    @Operation(summary = "Get all support tickets across platform (Admin)")
    public ResponseEntity<ApiResponse<List<SupportTicketDto>>> getAllTickets() {
        return ResponseEntity.ok(ApiResponse.ok("All tickets fetched successfully", supportTicketService.getAllTickets()));
    }

    @PutMapping("/{id}/reply")
    @Operation(summary = "Admin replies to and resolves a ticket")
    public ResponseEntity<ApiResponse<SupportTicketDto>> replyToTicket(
            @PathVariable Long id,
            @Valid @RequestBody ReplyTicketRequest request) {
        SupportTicketDto ticket = supportTicketService.replyToTicket(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Ticket updated successfully", ticket));
    }
}
