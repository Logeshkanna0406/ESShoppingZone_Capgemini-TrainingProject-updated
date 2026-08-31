package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.*;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@Tag(name = "Profiles", description = "User profile and address management endpoints")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register profile directly")
    public ResponseEntity<ProfileDto> register(@Valid @RequestBody RegisterRequest request) {
        ProfileDto created = profileService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by ID")
    public ResponseEntity<ProfileDto> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(profileService.getProfileById(id));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get user profile by username")
    public ResponseEntity<ProfileDto> getProfileByUsername(@PathVariable String username) {
        return ResponseEntity.ok(profileService.getProfileByUsername(username));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user profile by email")
    public ResponseEntity<ProfileDto> getProfileByEmail(@PathVariable String email) {
        return ResponseEntity.ok(profileService.getProfileByEmail(email));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Get users by Role")
    public ResponseEntity<List<ProfileDto>> getProfilesByRole(@PathVariable Role role) {
        return ResponseEntity.ok(profileService.getProfilesByRole(role));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<ProfileDto> updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user profile")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@PathVariable Long id) {
        profileService.deleteProfile(id);
        return ResponseEntity.ok(ApiResponse.ok("Profile deleted successfully", null));
    }

    // Admin endpoints
    @GetMapping("/admin/users")
    @Operation(summary = "Admin: List all user profiles")
    public ResponseEntity<List<ProfileDto>> getAllProfilesForAdmin() {
        return ResponseEntity.ok(profileService.getAllProfiles());
    }

    @RequestMapping(value = "/admin/users/{id}/active", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.POST})
    @Operation(summary = "Admin: Block or unblock a user account")
    public ResponseEntity<ApiResponse<Void>> toggleUserActiveStatus(@PathVariable Long id, @RequestBody UserStatusUpdateDto dto) {
        profileService.updateActiveStatus(id, dto.isActive());
        String status = dto.isActive() ? "unblocked" : "blocked";
        return ResponseEntity.ok(ApiResponse.ok("User has been " + status + " successfully", null));
    }

    // Address endpoints
    @PostMapping("/{id}/addresses")
    @Operation(summary = "Add an address to customer profile")
    public ResponseEntity<AddressDto> addAddress(@PathVariable Long id, @Valid @RequestBody AddressDto addressDto) {
        AddressDto saved = profileService.addAddress(id, addressDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}/addresses")
    @Operation(summary = "Get all addresses for a user profile")
    public ResponseEntity<List<AddressDto>> getAddressesByProfileId(@PathVariable Long id) {
        return ResponseEntity.ok(profileService.getAddressesByProfileId(id));
    }

    @GetMapping("/customer/{customerId}/addresses")
    @Operation(summary = "Get all addresses for a customer ID")
    public ResponseEntity<List<AddressDto>> getAddressesByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(profileService.getAddressesByCustomerId(customerId));
    }

    @PutMapping("/addresses/{addressId}")
    @Operation(summary = "Update an address")
    public ResponseEntity<AddressDto> updateAddress(@PathVariable Long addressId, @Valid @RequestBody AddressDto addressDto) {
        AddressDto updated = profileService.updateAddress(addressId, addressDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/addresses/{addressId}")
    @Operation(summary = "Delete an address")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long addressId) {
        profileService.deleteAddress(addressId);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted successfully", null));
    }

    @PutMapping("/{id}/change-password")
    @Operation(summary = "Change password for user profile")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody com.eshoppingzone.profile.dto.ChangePasswordRequest request) {
        profileService.changePassword(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully", null));
    }

    @PutMapping("/merchants/{id}/approval")
    @Operation(summary = "Admin: Approve or reject merchant/delivery agent registration")
    public ResponseEntity<ApiResponse<Void>> updateApproval(
            @PathVariable Long id,
            @RequestParam String status) {
        profileService.updateApprovalStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("Approval status updated to " + status, null));
    }
}
