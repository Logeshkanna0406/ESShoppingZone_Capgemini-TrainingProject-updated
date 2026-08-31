package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.AuthResponse;
import com.eshoppingzone.profile.dto.LoginRequest;
import com.eshoppingzone.profile.dto.RegisterRequest;
import com.eshoppingzone.profile.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user registration, login, and OAuth verification")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user (Customer, Merchant, Delivery Agent)")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user with username/email and password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/oauth/verify")
    @Operation(summary = "Verify or auto-register an OAuth user (e.g. GitHub)")
    public ResponseEntity<AuthResponse> oauthVerify(@RequestBody Map<String, String> oauthPayload) {
        String email = oauthPayload.get("email");
        String name = oauthPayload.get("name");
        String username = oauthPayload.get("username");
        String avatarUrl = oauthPayload.get("avatarUrl");
        AuthResponse response = authService.oauthLoginOrCreate(email, name, username, avatarUrl);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset OTP/token")
    public ResponseEntity<Map<String, Object>> forgotPassword(@Valid @RequestBody com.eshoppingzone.profile.dto.ForgotPasswordRequest request) {
        String token = authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "OTP sent to this email",
                "resetToken", token
        ));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using OTP/token")
    public ResponseEntity<Map<String, Object>> resetPassword(@Valid @RequestBody com.eshoppingzone.profile.dto.ResetPasswordRequest request) {
        authService.resetPassword(request.getEmail(), request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Password has been successfully reset. You can now login."
        ));
    }
}
