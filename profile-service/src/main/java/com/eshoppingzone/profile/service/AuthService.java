package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.AuthResponse;
import com.eshoppingzone.profile.dto.LoginRequest;
import com.eshoppingzone.profile.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse oauthLoginOrCreate(String email, String name, String username, String avatarUrl);
    String forgotPassword(String email);
    void resetPassword(String email, String token, String newPassword);
}
