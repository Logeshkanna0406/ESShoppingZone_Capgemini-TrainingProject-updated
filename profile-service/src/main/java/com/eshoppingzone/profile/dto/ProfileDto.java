package com.eshoppingzone.profile.dto;

import com.eshoppingzone.profile.entity.Role;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileDto {
    private Long profileId;
    private String username;
    private String fullName;
    private String image;
    private String email;
    private String mobileNumber;
    private String about;
    private LocalDate dateOfBirth;
    private String gender;
    private Role role;
    private boolean active;
    private String approvalStatus;
    private String licenseNumber;
    private String vehicleNumber;
    private List<AddressDto> addresses;
}
