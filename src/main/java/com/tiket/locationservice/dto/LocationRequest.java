package com.tiket.locationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LocationRequest {

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    @NotNull
    private BigDecimal latitude;

    @NotNull
    private BigDecimal longitude;
}