package com.eshoppingzone.profile.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long profileId;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(columnDefinition = "TEXT")
    private String image;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 20)
    private String mobileNumber;

    @Column(length = 500)
    private String about;

    private LocalDate dateOfBirth;

    @Column(length = 20)
    private String gender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Column(nullable = false, length = 255)
    private String password;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 30)
    @Builder.Default
    private String approvalStatus = "APPROVED"; // APPROVED, PENDING, REJECTED

    @Column(length = 100)
    private String licenseNumber;

    @Column(length = 50)
    private String vehicleNumber;

    @Column(length = 100)
    private String resetToken;

    private java.time.LocalDateTime resetTokenExpiry;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();
}
