package com.coworking.dto.response;

import com.coworking.enums.AmenityStatus;

import java.time.LocalDateTime;

public class AmenityResponseDTO {

    private Long id;
    private String amenityName;
    private String description;
    private AmenityStatus availabilityStatus;
    private Long workspaceId;
    private String workspaceName;
    private LocalDateTime createdAt;

    public AmenityResponseDTO() {}

    private AmenityResponseDTO(Builder b) {
        this.id = b.id; this.amenityName = b.amenityName; this.description = b.description;
        this.availabilityStatus = b.availabilityStatus; this.workspaceId = b.workspaceId;
        this.workspaceName = b.workspaceName; this.createdAt = b.createdAt;
    }

    public Long getId() { return id; }
    public String getAmenityName() { return amenityName; }
    public String getDescription() { return description; }
    public AmenityStatus getAvailabilityStatus() { return availabilityStatus; }
    public Long getWorkspaceId() { return workspaceId; }
    public String getWorkspaceName() { return workspaceName; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private String amenityName; private String description;
        private AmenityStatus availabilityStatus; private Long workspaceId;
        private String workspaceName; private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder amenityName(String v) { this.amenityName = v; return this; }
        public Builder description(String v) { this.description = v; return this; }
        public Builder availabilityStatus(AmenityStatus v) { this.availabilityStatus = v; return this; }
        public Builder workspaceId(Long v) { this.workspaceId = v; return this; }
        public Builder workspaceName(String v) { this.workspaceName = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public AmenityResponseDTO build() { return new AmenityResponseDTO(this); }
    }
}
