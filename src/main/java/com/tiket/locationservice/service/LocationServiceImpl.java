package com.tiket.locationservice.service;

import com.tiket.locationservice.dto.LocationRequest;
import com.tiket.locationservice.dto.LocationResponse;
import com.tiket.locationservice.entity.Location;
import com.tiket.locationservice.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Override
    public List<LocationResponse> getAllLocations() {

        return locationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Override
    public List<LocationResponse> createLocations(
            List<LocationRequest> locationRequests) {

        List<Location> locations = locationRequests.stream()
                .map(locationRequest -> Location.builder()
                        .address(locationRequest.getAddress())
                        .city(locationRequest.getCity())
                        .latitude(locationRequest.getLatitude())
                        .longitude(locationRequest.getLongitude())
                        .build())
                .toList();

        List<Location> savedLocations =
                locationRepository.saveAll(locations);

        return savedLocations.stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Override
    public LocationResponse createLocation(LocationRequest locationRequest) {

        Location location = Location.builder()
                .address(locationRequest.getAddress())
                .city(locationRequest.getCity())
                .latitude(locationRequest.getLatitude())
                .longitude(locationRequest.getLongitude())
                .build();

        Location savedLocation = locationRepository.save(location);

        return mapToResponse(savedLocation);
    }
    @Override
    public LocationResponse getLocationById(Long locationId) {

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() ->
                        new RuntimeException("Location not found with id: " + locationId)
                );

        return mapToResponse(location);
    }


    private LocationResponse mapToResponse(Location location) {

        LocationResponse response = new LocationResponse();

        response.setLocationId(location.getLocationId());
        response.setAddress(location.getAddress());
        response.setCity(location.getCity());
        response.setLatitude(location.getLatitude());
        response.setLongitude(location.getLongitude());

        return response;
    }
}