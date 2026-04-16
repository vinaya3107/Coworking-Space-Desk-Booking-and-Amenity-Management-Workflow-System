package com.coworking.repository;

import com.coworking.entity.AmenityReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AmenityReservationRepository extends JpaRepository<AmenityReservation, Long> {
}
