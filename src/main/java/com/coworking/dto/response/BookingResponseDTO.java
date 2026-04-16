package com.coworking.dto.response;

import com.coworking.enums.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class BookingResponseDTO {

    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private Long deskId;
    private String deskNumber;
    private String deskType;
    private Long workspaceId;
    private String workspaceName;
    private String workspaceLocation;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private BookingStatus bookingStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BookingResponseDTO() {}

    private BookingResponseDTO(Builder b) {
        this.id = b.id; this.userId = b.userId; this.userName = b.userName;
        this.userEmail = b.userEmail; this.deskId = b.deskId; this.deskNumber = b.deskNumber;
        this.deskType = b.deskType; this.workspaceId = b.workspaceId;
        this.workspaceName = b.workspaceName; this.workspaceLocation = b.workspaceLocation;
        this.bookingDate = b.bookingDate; this.startTime = b.startTime; this.endTime = b.endTime;
        this.bookingStatus = b.bookingStatus; this.createdAt = b.createdAt; this.updatedAt = b.updatedAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getUserEmail() { return userEmail; }
    public Long getDeskId() { return deskId; }
    public String getDeskNumber() { return deskNumber; }
    public String getDeskType() { return deskType; }
    public Long getWorkspaceId() { return workspaceId; }
    public String getWorkspaceName() { return workspaceName; }
    public String getWorkspaceLocation() { return workspaceLocation; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public BookingStatus getBookingStatus() { return bookingStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private Long userId; private String userName; private String userEmail;
        private Long deskId; private String deskNumber; private String deskType;
        private Long workspaceId; private String workspaceName; private String workspaceLocation;
        private LocalDate bookingDate; private LocalTime startTime; private LocalTime endTime;
        private BookingStatus bookingStatus; private LocalDateTime createdAt; private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder userId(Long v) { this.userId = v; return this; }
        public Builder userName(String v) { this.userName = v; return this; }
        public Builder userEmail(String v) { this.userEmail = v; return this; }
        public Builder deskId(Long v) { this.deskId = v; return this; }
        public Builder deskNumber(String v) { this.deskNumber = v; return this; }
        public Builder deskType(String v) { this.deskType = v; return this; }
        public Builder workspaceId(Long v) { this.workspaceId = v; return this; }
        public Builder workspaceName(String v) { this.workspaceName = v; return this; }
        public Builder workspaceLocation(String v) { this.workspaceLocation = v; return this; }
        public Builder bookingDate(LocalDate v) { this.bookingDate = v; return this; }
        public Builder startTime(LocalTime v) { this.startTime = v; return this; }
        public Builder endTime(LocalTime v) { this.endTime = v; return this; }
        public Builder bookingStatus(BookingStatus v) { this.bookingStatus = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public Builder updatedAt(LocalDateTime v) { this.updatedAt = v; return this; }
        public BookingResponseDTO build() { return new BookingResponseDTO(this); }
    }
}
