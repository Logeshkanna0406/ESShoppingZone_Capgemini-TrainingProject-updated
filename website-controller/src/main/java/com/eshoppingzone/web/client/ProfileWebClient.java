package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "profile-service-client", url = "${services.profile-service.url:http://localhost:8081}")
public interface ProfileWebClient {

    @PostMapping("/api/auth/login")
    AuthResponseDto login(@RequestBody LoginRequestDto request);

    @PostMapping("/api/auth/register")
    AuthResponseDto register(@RequestBody RegisterRequestDto request);

    @PostMapping("/api/auth/oauth/verify")
    AuthResponseDto oauthVerify(@RequestBody Map<String, String> oauthPayload);

    @GetMapping("/api/profiles/{id}")
    ProfileDto getProfileById(@PathVariable("id") Long id);

    @GetMapping("/api/profiles/username/{username}")
    ProfileDto getProfileByUsername(@PathVariable("username") String username);

    @GetMapping("/api/profiles/email/{email}")
    ProfileDto getProfileByEmail(@PathVariable("email") String email);

    @GetMapping("/api/profiles/role/{role}")
    List<ProfileDto> getProfilesByRole(@PathVariable("role") String role);

    @PutMapping("/api/profiles/{id}")
    ProfileDto updateProfile(@PathVariable("id") Long id, @RequestBody ProfileDto profileDto);

    @GetMapping("/api/profiles/admin/users")
    List<ProfileDto> getAllUsersForAdmin();

    @PutMapping("/api/profiles/admin/users/{id}/active")
    void toggleUserActiveStatus(@PathVariable("id") Long id, @RequestBody UserStatusUpdateDto dto);

    @PostMapping("/api/profiles/{id}/addresses")
    AddressDto addAddress(@PathVariable("id") Long id, @RequestBody AddressDto addressDto);

    @GetMapping("/api/profiles/{id}/addresses")
    List<AddressDto> getAddressesByProfileId(@PathVariable("id") Long id);

    @DeleteMapping("/api/profiles/addresses/{addressId}")
    void deleteAddress(@PathVariable("addressId") Long addressId);
}
