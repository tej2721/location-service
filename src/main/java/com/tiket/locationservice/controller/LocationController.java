package com.tiket.locationservice.controller;

import com.tiket.locationservice.dto.LocationRequest;
import com.tiket.locationservice.dto.LocationResponse;
import com.tiket.locationservice.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired
    private LocationService locationService;


    // =========================================================
    // CREATE LOCATION
    // =========================================================

    @PostMapping
    public ResponseEntity<LocationResponse> createLocation(
            @Valid @RequestBody LocationRequest locationRequest) {

        LocationResponse response =
                locationService.createLocation(
                        locationRequest
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // =========================================================
    // CREATE LOCATIONS - BULK
    // =========================================================

    @PostMapping("/bulk")
    public ResponseEntity<List<LocationResponse>> createLocations(
            @Valid @RequestBody List<LocationRequest> locationRequests) {

        List<LocationResponse> responses =
                locationService.createLocations(
                        locationRequests
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responses);
    }


    // =========================================================
    // GET LOCATION BY ID
    // =========================================================

    @GetMapping("/{locationId}")
    public ResponseEntity<LocationResponse> getLocationById(
            @PathVariable Long locationId) {

        LocationResponse response =
                locationService.getLocationById(
                        locationId
                );

        return ResponseEntity.ok(response);
    }


    // =========================================================
    // GET ALL LOCATIONS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<LocationResponse>> getAllLocations() {

        List<LocationResponse> response =
                locationService.getAllLocations();

        return ResponseEntity.ok(response);
    }
}