package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.*;
import com.eshoppingzone.profile.entity.Role;

import java.util.List;

public interface ProfileService {
    ProfileDto registerUser(RegisterRequest request);
    ProfileDto getProfileById(Long id);
    ProfileDto getProfileByUsername(String username);
    ProfileDto getProfileByEmail(String email);
    List<ProfileDto> getAllProfiles();
    List<ProfileDto> getProfilesByRole(Role role);
    ProfileDto updateProfile(Long id, UpdateProfileRequest request);
    void updateActiveStatus(Long id, boolean active);
    void deleteProfile(Long id);

    AddressDto addAddress(Long profileId, AddressDto addressDto);
    AddressDto updateAddress(Long addressId, AddressDto addressDto);
    List<AddressDto> getAddressesByProfileId(Long profileId);
    List<AddressDto> getAddressesByCustomerId(Long customerId);
    void deleteAddress(Long addressId);

    void changePassword(Long profileId, ChangePasswordRequest request);
    void updateApprovalStatus(Long profileId, String status);
}
