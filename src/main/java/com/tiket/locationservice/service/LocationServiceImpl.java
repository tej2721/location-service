package com.tiket.locationservice.service;

import com.tiket.locationservice.dto.LocationRequest;
import com.tiket.locationservice.dto.LocationResponse;
import com.tiket.locationservice.entity.Location;
import com.tiket.locationservice.exception.DuplicateLocationException;
import com.tiket.locationservice.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private LocationRepository locationRepository;


    // =========================================================
    // GET ALL LOCATIONS
    // =========================================================

    @Override
    public List<LocationResponse> getAllLocations() {

        return locationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // CREATE LOCATIONS - BULK
    // =========================================================

    @Override
    public List<LocationResponse> createLocations(
            List<LocationRequest> locationRequests) {

        List<Location> locations =
                new ArrayList<>();

        for (LocationRequest locationRequest :
                locationRequests) {

            String address =
                    locationRequest
                            .getAddress()
                            .trim();

            String city =
                    locationRequest
                            .getCity()
                            .trim();

            // =================================================
            // CHECK EXISTING DATABASE LOCATION
            // =================================================

            boolean alreadyExists =
                    locationRepository
                            .findByAddressIgnoreCaseAndCityIgnoreCase(
                                    address,
                                    city
                            )
                            .isPresent();

            if (alreadyExists) {

                throw new DuplicateLocationException(
                        "Location already present: "
                                + address
                                + ", "
                                + city
                );
            }

            // =================================================
            // CHECK DUPLICATE INSIDE SAME BULK REQUEST
            // =================================================

            boolean alreadyInRequest =
                    locations.stream()
                            .anyMatch(location ->
                                    location.getAddress()
                                            .equalsIgnoreCase(address)
                                            &&
                                            location.getCity()
                                                    .equalsIgnoreCase(city)
                            );

            if (alreadyInRequest) {

                throw new DuplicateLocationException(
                        "Duplicate location in request: "
                                + address
                                + ", "
                                + city
                );
            }

            // =================================================
            // CREATE LOCATION
            // =================================================

            Location location =
                    Location.builder()
                            .address(address)
                            .city(city)
                            .latitude(
                                    locationRequest.getLatitude()
                            )
                            .longitude(
                                    locationRequest.getLongitude()
                            )
                            .build();

            locations.add(location);
        }

        // =====================================================
        // SAVE ALL
        // =====================================================

        try {

            List<Location> savedLocations =
                    locationRepository.saveAll(locations);

            return savedLocations.stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (DataIntegrityViolationException exception) {

            throw new DuplicateLocationException(
                    "Duplicate location already present."
            );
        }
    }


    // =========================================================
    // CREATE SINGLE LOCATION
    // =========================================================

    @Override
    public LocationResponse createLocation(
            LocationRequest locationRequest) {

        String address =
                locationRequest
                        .getAddress()
                        .trim();

        String city =
                locationRequest
                        .getCity()
                        .trim();

        // =====================================================
        // CHECK DUPLICATE
        // =====================================================

        boolean alreadyExists =
                locationRepository
                        .findByAddressIgnoreCaseAndCityIgnoreCase(
                                address,
                                city
                        )
                        .isPresent();

        if (alreadyExists) {

            throw new DuplicateLocationException(
                    "Location already present: "
                            + address
                            + ", "
                            + city
            );
        }

        // =====================================================
        // CREATE LOCATION
        // =====================================================

        Location location =
                Location.builder()
                        .address(address)
                        .city(city)
                        .latitude(
                                locationRequest.getLatitude()
                        )
                        .longitude(
                                locationRequest.getLongitude()
                        )
                        .build();

        // =====================================================
        // SAVE LOCATION
        // =====================================================

        try {

            Location savedLocation =
                    locationRepository.save(location);

            return mapToResponse(savedLocation);

        } catch (DataIntegrityViolationException exception) {

            throw new DuplicateLocationException(
                    "Location already present: "
                            + address
                            + ", "
                            + city
            );
        }
    }


    // =========================================================
    // GET LOCATION BY ID
    // =========================================================

    @Override
    public LocationResponse getLocationById(
            Long locationId) {

        Location location =
                locationRepository
                        .findById(locationId)
                        .orElseThrow(
                                () ->
                                        new RuntimeException(
                                                "Location not found with id: "
                                                        + locationId
                                        )
                        );

        return mapToResponse(location);
    }


    // =========================================================
    // MAP ENTITY TO RESPONSE
    // =========================================================

    private LocationResponse mapToResponse(
            Location location) {

        LocationResponse response =
                new LocationResponse();

        response.setLocationId(
                location.getLocationId()
        );

        response.setAddress(
                location.getAddress()
        );

        response.setCity(
                location.getCity()
        );

        response.setLatitude(
                location.getLatitude()
        );

        response.setLongitude(
                location.getLongitude()
        );

        return response;
    }
}