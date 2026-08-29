package com.eshoppingzone.profile.repository;

import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUsername(String username);
    Optional<UserProfile> findByEmail(String email);
    Optional<UserProfile> findByMobileNumber(String mobileNumber);
    Optional<UserProfile> findByUsernameOrEmail(String username, String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<UserProfile> findByRole(Role role);
}
