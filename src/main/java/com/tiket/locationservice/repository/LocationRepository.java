package com.tiket.locationservice.repository;

import com.tiket.locationservice.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository
        extends JpaRepository<Location, Long> {

    Optional<Location> findByAddressIgnoreCaseAndCityIgnoreCase(
            String address,
            String city
    );
}
