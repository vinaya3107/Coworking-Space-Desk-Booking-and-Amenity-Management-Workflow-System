package com.coworking.service;

import com.coworking.dto.request.AmenityReservationRequestDTO;
import com.coworking.dto.response.AmenityReservationResponseDTO;
import com.coworking.entity.Amenity;
import com.coworking.entity.AmenityReservation;
import com.coworking.entity.User;
import com.coworking.enums.AmenityStatus;
import com.coworking.enums.ReservationStatus;
import com.coworking.exception.BusinessException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.AmenityRepository;
import com.coworking.repository.AmenityReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
public class AmenityReservationService {

    private static final Logger log = LoggerFactory.getLogger(AmenityReservationService.class);

    private final AmenityReservationRepository repository;
    private final UserService userService;
    private final AmenityRepository amenityRepository; // Instead of AmenityService to avoid circular references if it accesses this back

    public AmenityReservationService(AmenityReservationRepository repository,
                                     UserService userService,
                                     com.coworking.repository.AmenityRepository amenityRepository) {
        this.repository = repository;
        this.userService = userService;
        this.amenityRepository = amenityRepository;
    }

    @Transactional
    public AmenityReservationResponseDTO createReservation(AmenityReservationRequestDTO request) {
        log.info("Creating amenity reservation: amenityId={}, userId={}", request.getAmenityId(), request.getUserId());

        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new BusinessException("Start time must be before end time");
        }

        User user = userService.getUserEntityById(request.getUserId());
        Amenity amenity = amenityRepository.findById(request.getAmenityId())
                .orElseThrow(() -> new ResourceNotFoundException("Amenity", request.getAmenityId()));

        if (amenity.getAvailabilityStatus() == AmenityStatus.UNAVAILABLE) {
            throw new BusinessException("Amenity is currently UNAVAILABLE");
        }

        AmenityReservation reservation = AmenityReservation.builder()
                .user(user)
                .amenity(amenity)
                .reservationDate(request.getReservationDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(ReservationStatus.PENDING)
                .build();

        AmenityReservation saved = repository.save(reservation);
        log.info("AmenityReservation created id={} status=PENDING", saved.getId());
        return toResponseDTO(saved);
    }

    @Transactional
    public AmenityReservationResponseDTO approveReservation(Long id) {
        AmenityReservation reservation = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AmenityReservation", id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("Can only approve PENDING reservations. Current status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.APPROVED);
        AmenityReservation saved = repository.save(reservation);

        log.info("AmenityReservation id={} approved", saved.getId());
        return toResponseDTO(saved);
    }

    private AmenityReservationResponseDTO toResponseDTO(AmenityReservation reservation) {
        return AmenityReservationResponseDTO.builder()
                .id(reservation.getId())
                .userId(reservation.getUser().getId())
                .userName(reservation.getUser().getName())
                .amenityId(reservation.getAmenity().getId())
                .amenityName(reservation.getAmenity().getAmenityName())
                .reservationDate(reservation.getReservationDate())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .build();
    }
}
