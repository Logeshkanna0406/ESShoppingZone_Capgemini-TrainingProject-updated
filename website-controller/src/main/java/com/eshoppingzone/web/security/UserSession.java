package com.eshoppingzone.web.security;

import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSession implements Serializable {
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String role;
    private String token;
    private String mobileNumber;

    public static UserSession from(AuthResponseDto auth) {
        if (auth == null) return null;
        return UserSession.builder()
                .userId(auth.getUserId())
                .username(auth.getUsername())
                .fullName(auth.getFullName())
                .email(auth.getEmail())
                .role(auth.getRole())
                .token(auth.getToken())
                .mobileNumber(auth.getMobileNumber())
                .build();
    }
}
