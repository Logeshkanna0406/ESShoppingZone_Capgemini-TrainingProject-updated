package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.ProfileDto;
import com.eshoppingzone.profile.dto.RegisterRequest;
import com.eshoppingzone.profile.dto.UpdateProfileRequest;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.DuplicateResourceException;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.repository.AddressRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserProfileRepository profileRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private UserProfile testProfile;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        testProfile = UserProfile.builder()
                .profileId(1L)
                .username("testuser")
                .fullName("Test User")
                .email("test@example.com")
                .mobileNumber("9876543210")
                .about("Test bio")
                .dateOfBirth(LocalDate.of(1995, 1, 1))
                .gender("MALE")
                .role(Role.CUSTOMER)
                .password("encoded_pass")
                .active(true)
                .build();

        registerRequest = RegisterRequest.builder()
                .username("testuser")
                .fullName("Test User")
                .email("test@example.com")
                .mobileNumber("9876543210")
                .about("Test bio")
                .dateOfBirth(LocalDate.of(1995, 1, 1))
                .gender("MALE")
                .role(Role.CUSTOMER)
                .password("Password@123")
                .build();
    }

    @Test
    @DisplayName("Register User - Success")
    void registerUser_Success() {
        when(profileRepository.existsByUsername(anyString())).thenReturn(false);
        when(profileRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(profileRepository.save(any(UserProfile.class))).thenReturn(testProfile);

        ProfileDto result = profileService.registerUser(registerRequest);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        verify(profileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Register User - Duplicate Username Throws DuplicateResourceException")
    void registerUser_DuplicateUsername_ThrowsException() {
        when(profileRepository.existsByUsername("testuser")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> profileService.registerUser(registerRequest));
        verify(profileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Register User - Duplicate Email Throws DuplicateResourceException")
    void registerUser_DuplicateEmail_ThrowsException() {
        when(profileRepository.existsByUsername("testuser")).thenReturn(false);
        when(profileRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> profileService.registerUser(registerRequest));
        verify(profileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Get Profile By ID - Success")
    void getProfileById_Success() {
        when(profileRepository.findById(1L)).thenReturn(Optional.of(testProfile));

        ProfileDto result = profileService.getProfileById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProfileId());
        assertEquals("testuser", result.getUsername());
    }

    @Test
    @DisplayName("Get Profile By ID - Not Found Throws ResourceNotFoundException")
    void getProfileById_NotFound_ThrowsException() {
        when(profileRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> profileService.getProfileById(999L));
    }

    @Test
    @DisplayName("Update Profile - Success")
    void updateProfile_Success() {
        UpdateProfileRequest updateReq = UpdateProfileRequest.builder()
                .fullName("Updated Name")
                .email("test@example.com")
                .mobileNumber("9999999999")
                .about("Updated About")
                .build();

        when(profileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        when(profileRepository.save(any(UserProfile.class))).thenReturn(testProfile);

        ProfileDto result = profileService.updateProfile(1L, updateReq);

        assertNotNull(result);
        verify(profileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Delete Profile - Success")
    void deleteProfile_Success() {
        when(profileRepository.findById(1L)).thenReturn(Optional.of(testProfile));
        doNothing().when(profileRepository).delete(testProfile);

        assertDoesNotThrow(() -> profileService.deleteProfile(1L));
        verify(profileRepository, times(1)).delete(testProfile);
    }
}
