package com.eshoppingzone.profile.dto;

import com.eshoppingzone.profile.entity.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private boolean success;
    private String message;
    private String token;
    private Role role;
    private Long userId;
    private String username;
    private String email;
}
