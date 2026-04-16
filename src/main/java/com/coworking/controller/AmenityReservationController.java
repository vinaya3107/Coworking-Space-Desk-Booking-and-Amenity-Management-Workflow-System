package com.coworking.controller;

import com.coworking.dto.request.AmenityReservationRequestDTO;
import com.coworking.dto.response.AmenityReservationResponseDTO;
import com.coworking.service.AmenityReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/amenity-reservations")
public class AmenityReservationController {

    private final AmenityReservationService service;

    public AmenityReservationController(AmenityReservationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AmenityReservationResponseDTO> createReservation(@Valid @RequestBody AmenityReservationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createReservation(request));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<AmenityReservationResponseDTO> approveReservation(@PathVariable Long id) {
        return ResponseEntity.ok(service.approveReservation(id));
    }
}
