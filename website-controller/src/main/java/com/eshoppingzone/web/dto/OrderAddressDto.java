package com.eshoppingzone.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAddressDto implements Serializable {
    private String fullName;
    private String mobileNumber;
    private String flatNumber;
    private String city;
    private String state;
    private int pincode;
    private String houseNumber;
    private String streetName;
    private String colonyName;
}
