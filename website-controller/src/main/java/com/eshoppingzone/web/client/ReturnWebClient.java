package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "return-service", url = "${services.return-service.url:http://localhost:8090}")
public interface ReturnWebClient {

    @PostMapping("/api/returns")
    ApiResponse<ReturnRequestDto> createReturn(@RequestBody CreateReturnRequest request);

    @GetMapping("/api/returns/{id}")
    ApiResponse<ReturnRequestDto> getReturnById(@PathVariable("id") Long id);

    @GetMapping("/api/returns/customer/{customerId}")
    ApiResponse<List<ReturnRequestDto>> getCustomerReturns(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/returns/admin/all")
    ApiResponse<List<ReturnRequestDto>> getAllReturns();

    @PutMapping("/api/returns/{id}/status")
    ApiResponse<ReturnRequestDto> updateStatus(@PathVariable("id") Long id, @RequestBody UpdateReturnStatusRequest request);
}
