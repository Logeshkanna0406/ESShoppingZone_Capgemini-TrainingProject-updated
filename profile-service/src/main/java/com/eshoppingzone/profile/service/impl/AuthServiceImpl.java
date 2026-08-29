package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.AuthResponse;
import com.eshoppingzone.profile.dto.LoginRequest;
import com.eshoppingzone.profile.dto.RegisterRequest;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.DuplicateResourceException;
import com.eshoppingzone.profile.exception.UnauthorizedException;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.security.JwtService;
import com.eshoppingzone.profile.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserProfileRepository profileRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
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
                .image(request.getImage() != null ? request.getImage() : "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150")
                .role(assignedRole)
                .password(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .build();

        UserProfile saved = profileRepository.save(profile);
        String token = jwtService.generateToken(saved.getProfileId(), saved.getUsername(), saved.getRole());

        return AuthResponse.builder()
                .success(true)
                .message("Registration successful")
                .token(token)
                .role(saved.getRole())
                .userId(saved.getProfileId())
                .username(saved.getUsername())
                .email(saved.getEmail())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.getUsernameOrEmail();
        UserProfile user = profileRepository.findByUsername(identifier)
                .or(() -> profileRepository.findByEmail(identifier))
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!user.isActive()) {
            throw new UnauthorizedException("Account has been deactivated. Please contact support.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String token = jwtService.generateToken(user.getProfileId(), user.getUsername(), user.getRole());

        return AuthResponse.builder()
                .success(true)
                .message("Login successful")
                .token(token)
                .role(user.getRole())
                .userId(user.getProfileId())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse oauthLoginOrCreate(String email, String name, String username, String avatarUrl) {
        UserProfile user = profileRepository.findByEmail(email).orElse(null);

        if (user == null) {
            String safeUsername = username;
            if (safeUsername == null || profileRepository.existsByUsername(safeUsername)) {
                safeUsername = "gh_" + UUID.randomUUID().toString().substring(0, 8);
            }

            user = UserProfile.builder()
                    .username(safeUsername)
                    .fullName(name != null ? name : "GitHub User")
                    .email(email)
                    .image(avatarUrl != null ? avatarUrl : "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150")
                    .role(Role.CUSTOMER)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .active(true)
                    .build();

            user = profileRepository.save(user);
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("Account has been deactivated. Please contact support.");
        }

        String token = jwtService.generateToken(user.getProfileId(), user.getUsername(), user.getRole());

        return AuthResponse.builder()
                .success(true)
                .message("OAuth login successful")
                .token(token)
                .role(user.getRole())
                .userId(user.getProfileId())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }
}
