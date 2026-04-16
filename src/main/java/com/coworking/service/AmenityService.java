package com.coworking.service;

import com.coworking.dto.request.AmenityRequestDTO;
import com.coworking.dto.response.AmenityResponseDTO;
import com.coworking.entity.Amenity;
import com.coworking.entity.Workspace;
import com.coworking.enums.AmenityStatus;
import com.coworking.repository.AmenityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AmenityService {

    private static final Logger log = LoggerFactory.getLogger(AmenityService.class);

    private final AmenityRepository amenityRepository;
    private final WorkspaceService workspaceService;

    public AmenityService(AmenityRepository amenityRepository, WorkspaceService workspaceService) {
        this.amenityRepository = amenityRepository;
        this.workspaceService = workspaceService;
    }

    @Transactional
    public AmenityResponseDTO createAmenity(AmenityRequestDTO request) {
        log.info("Creating amenity '{}' for workspace {}", request.getAmenityName(), request.getWorkspaceId());

        Workspace workspace = workspaceService.getWorkspaceEntityById(request.getWorkspaceId());

        Amenity amenity = Amenity.builder()
                .amenityName(request.getAmenityName())
                .description(request.getDescription())
                .availabilityStatus(AmenityStatus.AVAILABLE)
                .workspace(workspace)
                .build();

        Amenity saved = amenityRepository.save(amenity);
        log.info("Amenity created id={}", saved.getId());
        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<AmenityResponseDTO> getAllAmenities() {
        return amenityRepository.findAll()
                .stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AmenityResponseDTO> getAmenitiesByWorkspace(Long workspaceId) {
        return amenityRepository.findByWorkspaceId(workspaceId)
                .stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    private AmenityResponseDTO toResponseDTO(Amenity amenity) {
        return AmenityResponseDTO.builder()
                .id(amenity.getId())
                .amenityName(amenity.getAmenityName())
                .description(amenity.getDescription())
                .availabilityStatus(amenity.getAvailabilityStatus())
                .workspaceId(amenity.getWorkspace().getId())
                .workspaceName(amenity.getWorkspace().getWorkspaceName())
                .createdAt(amenity.getCreatedAt())
                .build();
    }
}
