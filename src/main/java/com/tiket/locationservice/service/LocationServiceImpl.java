package com.tiket.locationservice.service;

import com.tiket.locationservice.dto.LocationRequest;
import com.tiket.locationservice.dto.LocationResponse;
import com.tiket.locationservice.entity.Location;
import com.tiket.locationservice.exception.DuplicateLocationException;
import com.tiket.locationservice.exception.LocationNotFoundException;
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

        try {

            return locationRepository.findAll()
                    .stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Unable to retrieve locations."
            );
        }
    }


    // =========================================================
    // CREATE LOCATIONS - BULK
    // =========================================================

    @Override
    public List<LocationResponse> createLocations(
            List<LocationRequest> locationRequests) {

        if (locationRequests == null
                || locationRequests.isEmpty()) {

            throw new IllegalArgumentException(
                    "Location request list cannot be empty."
            );
        }

        List<Location> locations =
                new ArrayList<>();

        for (LocationRequest locationRequest :
                locationRequests) {

            if (locationRequest == null) {

                throw new IllegalArgumentException(
                        "Location request cannot be null."
                );
            }

            // =================================================
            // VALIDATE ADDRESS
            // =================================================

            if (locationRequest.getAddress() == null
                    || locationRequest.getAddress().isBlank()) {

                throw new IllegalArgumentException(
                        "Address is required."
                );
            }

            // =================================================
            // VALIDATE CITY
            // =================================================

            if (locationRequest.getCity() == null
                    || locationRequest.getCity().isBlank()) {

                throw new IllegalArgumentException(
                        "City is required."
                );
            }

            // =================================================
            // VALIDATE COORDINATES
            // =================================================

            if (locationRequest.getLatitude() == null) {

                throw new IllegalArgumentException(
                        "Latitude is required."
                );
            }

            if (locationRequest.getLongitude() == null) {

                throw new IllegalArgumentException(
                        "Longitude is required."
                );
            }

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
                    locationRepository.saveAll(
                            locations
                    );

            return savedLocations.stream()
                    .map(this::mapToResponse)
                    .toList();

        } catch (DataIntegrityViolationException exception) {

            throw new DuplicateLocationException(
                    "One or more locations are already present."
            );
        }
    }


    // =========================================================
    // CREATE SINGLE LOCATION
    // =========================================================

    @Override
    public LocationResponse createLocation(
            LocationRequest locationRequest) {

        if (locationRequest == null) {

            throw new IllegalArgumentException(
                    "Location request cannot be null."
            );
        }

        // =====================================================
        // VALIDATE ADDRESS
        // =====================================================

        if (locationRequest.getAddress() == null
                || locationRequest.getAddress().isBlank()) {

            throw new IllegalArgumentException(
                    "Address is required."
            );
        }

        // =====================================================
        // VALIDATE CITY
        // =====================================================

        if (locationRequest.getCity() == null
                || locationRequest.getCity().isBlank()) {

            throw new IllegalArgumentException(
                    "City is required."
            );
        }

        // =====================================================
        // VALIDATE LATITUDE
        // =====================================================

        if (locationRequest.getLatitude() == null) {

            throw new IllegalArgumentException(
                    "Latitude is required."
            );
        }

        // =====================================================
        // VALIDATE LONGITUDE
        // =====================================================

        if (locationRequest.getLongitude() == null) {

            throw new IllegalArgumentException(
                    "Longitude is required."
            );
        }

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
                    locationRepository.save(
                            location
                    );

            return mapToResponse(
                    savedLocation
            );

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

        if (locationId == null
                || locationId <= 0) {

            throw new IllegalArgumentException(
                    "Location ID must be greater than zero."
            );
        }

        Location location =
                locationRepository
                        .findById(locationId)
                        .orElseThrow(
                                () ->
                                        new LocationNotFoundException(
                                                "Location not found with id: "
                                                        + locationId
                                        )
                        );

        return mapToResponse(
                location
        );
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