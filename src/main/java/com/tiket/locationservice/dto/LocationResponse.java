package com.tiket.locationservice.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LocationResponse {

    private Long locationId;
    private String address;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
}