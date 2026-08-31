package com.eshoppingzone.returns.service;

import com.eshoppingzone.returns.dto.CreateReturnRequest;
import com.eshoppingzone.returns.dto.ReturnRequestDto;
import com.eshoppingzone.returns.dto.UpdateReturnStatusRequest;

import java.util.List;

public interface ReturnService {
    ReturnRequestDto createReturnRequest(CreateReturnRequest request);
    ReturnRequestDto getReturnById(Long id);
    List<ReturnRequestDto> getCustomerReturns(Long customerId);
    List<ReturnRequestDto> getAllReturns();
    ReturnRequestDto updateReturnStatus(Long id, UpdateReturnStatusRequest request);
}
