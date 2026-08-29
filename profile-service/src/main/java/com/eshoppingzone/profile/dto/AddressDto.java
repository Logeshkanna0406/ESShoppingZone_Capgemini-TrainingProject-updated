package com.eshoppingzone.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressDto {
    private Long addressId;
    private String fullName;
    private String mobileNumber;

    @NotBlank(message = "House number is required")
    private String houseNumber;

    @NotBlank(message = "Street name is required")
    private String streetName;

    private String colonyName;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[0-9]{5,6}$", message = "Pincode must be 5-6 digits")
    private String pincode;

    private Long customerId;
}
