package com.coworking.entity;

import com.coworking.enums.AmenityStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "amenities")
public class Amenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Amenity name is required")
    @Column(name = "amenity_name", nullable = false)
    private String amenityName;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private AmenityStatus availabilityStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Amenity() {}

    public Amenity(Long id, String amenityName, String description,
                   AmenityStatus availabilityStatus, Workspace workspace, LocalDateTime createdAt) {
        this.id = id;
        this.amenityName = amenityName;
        this.description = description;
        this.availabilityStatus = availabilityStatus;
        this.workspace = workspace;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.availabilityStatus == null) this.availabilityStatus = AmenityStatus.AVAILABLE;
    }

    // Getters
    public Long getId() { return id; }
    public String getAmenityName() { return amenityName; }
    public String getDescription() { return description; }
    public AmenityStatus getAvailabilityStatus() { return availabilityStatus; }
    public Workspace getWorkspace() { return workspace; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setAmenityName(String amenityName) { this.amenityName = amenityName; }
    public void setDescription(String description) { this.description = description; }
    public void setAvailabilityStatus(AmenityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }
    public void setWorkspace(Workspace workspace) { this.workspace = workspace; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String amenityName;
        private String description;
        private AmenityStatus availabilityStatus;
        private Workspace workspace;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder amenityName(String amenityName) { this.amenityName = amenityName; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder availabilityStatus(AmenityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; return this; }
        public Builder workspace(Workspace workspace) { this.workspace = workspace; return this; }

        public Amenity build() {
            return new Amenity(id, amenityName, description, availabilityStatus, workspace, null);
        }
    }
}
