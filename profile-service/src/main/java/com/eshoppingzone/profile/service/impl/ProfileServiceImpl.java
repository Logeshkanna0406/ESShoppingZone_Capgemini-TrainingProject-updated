package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.*;
import com.eshoppingzone.profile.entity.Address;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.DuplicateResourceException;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.repository.AddressRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.ProfileService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileServiceImpl(UserProfileRepository profileRepository,
                              AddressRepository addressRepository,
                              PasswordEncoder passwordEncoder) {
        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public ProfileDto registerUser(RegisterRequest request) {
        if (profileRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (profileRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        Role assignedRole = request.getRole() != null ? request.getRole() : Role.CUSTOMER;

        UserProfile profile = UserProfile.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .about(request.getAbout())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .image(request.getImage())
                .role(assignedRole)
                .password(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .build();

        UserProfile saved = profileRepository.save(profile);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileDto getProfileById(Long id) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + id));
        return mapToDto(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileDto getProfileByUsername(String username) {
        UserProfile profile = profileRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with username: " + username));
        return mapToDto(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileDto getProfileByEmail(String email) {
        UserProfile profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with email: " + email));
        return mapToDto(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileDto> getAllProfiles() {
        return profileRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileDto> getProfilesByRole(Role role) {
        return profileRepository.findByRole(role).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProfileDto updateProfile(Long id, UpdateProfileRequest request) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + id));

        if (!profile.getEmail().equalsIgnoreCase(request.getEmail()) && profileRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already in use by another account");
        }

        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setMobileNumber(request.getMobileNumber());
        profile.setAbout(request.getAbout());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        if (request.getImage() != null) {
            profile.setImage(request.getImage());
        }

        UserProfile updated = profileRepository.save(profile);
        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void updateActiveStatus(Long id, boolean active) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + id));
        profile.setActive(active);
        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void deleteProfile(Long id) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + id));
        profileRepository.delete(profile);
    }

    @Override
    @Transactional
    public AddressDto addAddress(Long profileId, AddressDto addressDto) {
        UserProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + profileId));

        Address address = Address.builder()
                .houseNumber(addressDto.getHouseNumber())
                .streetName(addressDto.getStreetName())
                .colonyName(addressDto.getColonyName())
                .city(addressDto.getCity())
                .state(addressDto.getState())
                .pincode(addressDto.getPincode())
                .customerId(profileId)
                .userProfile(profile)
                .build();

        Address saved = addressRepository.save(address);
        return mapToAddressDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDto> getAddressesByProfileId(Long profileId) {
        if (!profileRepository.existsById(profileId)) {
            throw new ResourceNotFoundException("User profile not found with id: " + profileId);
        }
        return addressRepository.findByUserProfileProfileId(profileId).stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDto> getAddressesByCustomerId(Long customerId) {
        return addressRepository.findByCustomerId(customerId).stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public AddressDto updateAddress(Long addressId, AddressDto addressDto) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        address.setHouseNumber(addressDto.getHouseNumber());
        address.setStreetName(addressDto.getStreetName());
        address.setColonyName(addressDto.getColonyName());
        address.setCity(addressDto.getCity());
        address.setState(addressDto.getState());
        address.setPincode(addressDto.getPincode());

        Address saved = addressRepository.save(address);
        return mapToAddressDto(saved);
    }

    @Override
    @Transactional
    public void changePassword(Long profileId, ChangePasswordRequest request) {
        UserProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + profileId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), profile.getPassword())) {
            throw new RuntimeException("Current password does not match");
        }

        profile.setPassword(passwordEncoder.encode(request.getNewPassword()));
        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void updateApprovalStatus(Long profileId, String status) {
        UserProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with id: " + profileId));
        profile.setApprovalStatus(status.toUpperCase());
        profileRepository.save(profile);
    }

    private ProfileDto mapToDto(UserProfile profile) {
        List<AddressDto> addressDtos = profile.getAddresses() != null ?
                profile.getAddresses().stream().map(this::mapToAddressDto).collect(Collectors.toList()) :
                List.of();

        return ProfileDto.builder()
                .profileId(profile.getProfileId())
                .username(profile.getUsername())
                .fullName(profile.getFullName())
                .image(profile.getImage())
                .email(profile.getEmail())
                .mobileNumber(profile.getMobileNumber())
                .about(profile.getAbout())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .role(profile.getRole())
                .active(profile.isActive())
                .approvalStatus(profile.getApprovalStatus() != null ? profile.getApprovalStatus() : "APPROVED")
                .licenseNumber(profile.getLicenseNumber())
                .vehicleNumber(profile.getVehicleNumber())
                .addresses(addressDtos)
                .build();
    }

    private AddressDto mapToAddressDto(Address address) {
        String fullName = address.getUserProfile() != null ? address.getUserProfile().getFullName() : null;
        String mobileNumber = address.getUserProfile() != null ? address.getUserProfile().getMobileNumber() : null;
        return AddressDto.builder()
                .addressId(address.getAddressId())
                .fullName(fullName != null ? fullName : "Customer")
                .mobileNumber(mobileNumber != null ? mobileNumber : "9876543210")
                .houseNumber(address.getHouseNumber())
                .streetName(address.getStreetName())
                .colonyName(address.getColonyName())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .customerId(address.getCustomerId())
                .build();
    }
}
