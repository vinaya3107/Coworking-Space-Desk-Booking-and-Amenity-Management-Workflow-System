package com.coworking.controller;

import com.coworking.dto.request.AmenityRequestDTO;
import com.coworking.dto.response.AmenityResponseDTO;
import com.coworking.service.AmenityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/amenities")
public class AmenityController {

    private final AmenityService amenityService;

    public AmenityController(AmenityService amenityService) {
        this.amenityService = amenityService;
    }

    /** POST /api/amenities — Create an amenity under a workspace */
    @PostMapping
    public ResponseEntity<AmenityResponseDTO> createAmenity(@Valid @RequestBody AmenityRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(amenityService.createAmenity(request));
    }

    /** GET /api/amenities?workspaceId=1 — Get all amenities (optionally by workspace) */
    @GetMapping
    public ResponseEntity<List<AmenityResponseDTO>> getAmenities(@RequestParam(required = false) Long workspaceId) {
        List<AmenityResponseDTO> amenities = (workspaceId != null)
                ? amenityService.getAmenitiesByWorkspace(workspaceId)
                : amenityService.getAllAmenities();
        return ResponseEntity.ok(amenities);
    }
}
