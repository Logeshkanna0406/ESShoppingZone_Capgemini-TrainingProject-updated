package com.eshoppingzone.profile.config;

import com.eshoppingzone.profile.entity.Address;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.repository.AddressRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserProfileRepository profileRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserProfileRepository profileRepository,
                      AddressRepository addressRepository,
                      PasswordEncoder passwordEncoder) {
        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (profileRepository.count() == 0) {
            String defaultPassword = passwordEncoder.encode("Password@123");

            // Customer 1
            UserProfile customer1 = UserProfile.builder()
                    .username("customer1")
                    .fullName("Rahul Sharma")
                    .email("customer1@example.com")
                    .mobileNumber("9876543210")
                    .about("Tech enthusiast and avid reader")
                    .dateOfBirth(LocalDate.of(1995, 5, 15))
                    .gender("MALE")
                    .image("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150")
                    .role(Role.CUSTOMER)
                    .password(defaultPassword)
                    .active(true)
                    .build();
            UserProfile savedCust1 = profileRepository.save(customer1);

            Address addr1 = Address.builder()
                    .houseNumber("Flat 402, Sunshine Heights")
                    .streetName("MG Road")
                    .colonyName("Indiranagar")
                    .city("Bengaluru")
                    .state("Karnataka")
                    .pincode("560038")
                    .customerId(savedCust1.getProfileId())
                    .userProfile(savedCust1)
                    .build();
            addressRepository.save(addr1);

            // Customer 2
            UserProfile customer2 = UserProfile.builder()
                    .username("customer2")
                    .fullName("Priya Patel")
                    .email("customer2@example.com")
                    .mobileNumber("9876543211")
                    .about("Fashion lover and gadget collector")
                    .dateOfBirth(LocalDate.of(1998, 8, 22))
                    .gender("FEMALE")
                    .image("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150")
                    .role(Role.CUSTOMER)
                    .password(defaultPassword)
                    .active(true)
                    .build();
            UserProfile savedCust2 = profileRepository.save(customer2);

            Address addr2 = Address.builder()
                    .houseNumber("B-12, Green Glen Layout")
                    .streetName("Outer Ring Road")
                    .colonyName("Bellandur")
                    .city("Bengaluru")
                    .state("Karnataka")
                    .pincode("560103")
                    .customerId(savedCust2.getProfileId())
                    .userProfile(savedCust2)
                    .build();
            addressRepository.save(addr2);

            // Merchant
            UserProfile merchant = UserProfile.builder()
                    .username("merchant")
                    .fullName("Apex Retailers Pvt Ltd")
                    .email("merchant@example.com")
                    .mobileNumber("9876543212")
                    .about("Official authorized seller for top electronic brands and lifestyle gear")
                    .dateOfBirth(LocalDate.of(1988, 1, 10))
                    .gender("OTHER")
                    .image("https://images.unsplash.com/photo-1560250097-0b93528c311a?w=150")
                    .role(Role.MERCHANT)
                    .password(defaultPassword)
                    .active(true)
                    .build();
            profileRepository.save(merchant);

            // Admin
            UserProfile admin = UserProfile.builder()
                    .username("admin")
                    .fullName("System Administrator")
                    .email("admin@example.com")
                    .mobileNumber("9876543213")
                    .about("EShoppingZone Super Administrator")
                    .dateOfBirth(LocalDate.of(1990, 3, 30))
                    .gender("MALE")
                    .image("https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150")
                    .role(Role.ADMIN)
                    .password(defaultPassword)
                    .active(true)
                    .build();
            profileRepository.save(admin);

            // Delivery Agent
            UserProfile delivery = UserProfile.builder()
                    .username("delivery")
                    .fullName("Vikram Singh")
                    .email("delivery@example.com")
                    .mobileNumber("9876543214")
                    .about("Express Logistics & Delivery Executive")
                    .dateOfBirth(LocalDate.of(1996, 11, 5))
                    .gender("MALE")
                    .image("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150")
                    .role(Role.DELIVERY_AGENT)
                    .password(defaultPassword)
                    .active(true)
                    .build();
            profileRepository.save(delivery);
        }
    }
}
