package com.coworking.dto.response;

import com.coworking.enums.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class AmenityReservationResponseDTO {

    private Long id;
    private Long userId;
    private String userName;
    private Long amenityId;
    private String amenityName;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AmenityReservationResponseDTO() {}

    private AmenityReservationResponseDTO(Builder b) {
        this.id = b.id; this.userId = b.userId; this.userName = b.userName;
        this.amenityId = b.amenityId; this.amenityName = b.amenityName;
        this.reservationDate = b.reservationDate; this.startTime = b.startTime;
        this.endTime = b.endTime; this.status = b.status;
        this.createdAt = b.createdAt; this.updatedAt = b.updatedAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public Long getAmenityId() { return amenityId; }
    public String getAmenityName() { return amenityName; }
    public LocalDate getReservationDate() { return reservationDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public ReservationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private Long userId; private String userName;
        private Long amenityId; private String amenityName;
        private LocalDate reservationDate; private LocalTime startTime;
        private LocalTime endTime; private ReservationStatus status;
        private LocalDateTime createdAt; private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder userId(Long uid) { this.userId = uid; return this; }
        public Builder userName(String un) { this.userName = un; return this; }
        public Builder amenityId(Long aid) { this.amenityId = aid; return this; }
        public Builder amenityName(String an) { this.amenityName = an; return this; }
        public Builder reservationDate(LocalDate val) { this.reservationDate = val; return this; }
        public Builder startTime(LocalTime val) { this.startTime = val; return this; }
        public Builder endTime(LocalTime val) { this.endTime = val; return this; }
        public Builder status(ReservationStatus val) { this.status = val; return this; }
        public Builder createdAt(LocalDateTime val) { this.createdAt = val; return this; }
        public Builder updatedAt(LocalDateTime val) { this.updatedAt = val; return this; }
        public AmenityReservationResponseDTO build() { return new AmenityReservationResponseDTO(this); }
    }
}
