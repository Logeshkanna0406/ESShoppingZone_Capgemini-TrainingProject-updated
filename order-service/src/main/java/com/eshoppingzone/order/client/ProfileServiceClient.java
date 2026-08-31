package com.eshoppingzone.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "profile-service", url = "${services.profile-service.url:http://localhost:8081}")
public interface ProfileServiceClient {

    @GetMapping("/api/profiles/role/{role}")
    List<OrderClientDtos.ProfileResponseDto> getProfilesByRole(@PathVariable("role") String role);
}
