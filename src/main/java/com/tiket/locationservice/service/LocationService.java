package com.tiket.locationservice.service;

import com.tiket.locationservice.dto.LocationRequest;
import com.tiket.locationservice.dto.LocationResponse;

import java.util.List;

public interface LocationService {

    LocationResponse getLocationById(Long locationId);
    LocationResponse createLocation(LocationRequest locationRequest);
    List<LocationResponse> getAllLocations();
    List<LocationResponse> createLocations(List<LocationRequest> locationRequests);
}
