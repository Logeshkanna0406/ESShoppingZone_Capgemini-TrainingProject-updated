package com.eshoppingzone.returns.controller;

import com.eshoppingzone.returns.dto.*;
import com.eshoppingzone.returns.service.ReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/returns")
@RequiredArgsConstructor
@Tag(name = "Returns", description = "Order Returns & Replacements Management APIs")
public class ReturnController {

    private final ReturnService returnService;

    @PostMapping
    @Operation(summary = "Create a return request for a delivered order")
    public ResponseEntity<ApiResponse<ReturnRequestDto>> createReturn(@Valid @RequestBody CreateReturnRequest request) {
        ReturnRequestDto created = returnService.createReturnRequest(request);
        return new ResponseEntity<>(ApiResponse.ok("Return request submitted successfully", created), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get return request by ID")
    public ResponseEntity<ApiResponse<ReturnRequestDto>> getReturnById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(returnService.getReturnById(id)));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all return requests by customer")
    public ResponseEntity<ApiResponse<List<ReturnRequestDto>>> getCustomerReturns(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(returnService.getCustomerReturns(customerId)));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Get all return requests across platform (Admin)")
    public ResponseEntity<ApiResponse<List<ReturnRequestDto>>> getAllReturns() {
        return ResponseEntity.ok(ApiResponse.ok(returnService.getAllReturns()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update return request status (Approve/Reject/Refund)")
    public ResponseEntity<ApiResponse<ReturnRequestDto>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReturnStatusRequest request) {
        ReturnRequestDto updated = returnService.updateReturnStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Return status updated successfully", updated));
    }
}
