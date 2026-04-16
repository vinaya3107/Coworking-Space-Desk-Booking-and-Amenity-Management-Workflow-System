package com.coworking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AmenityRequestDTO {

    @NotBlank(message = "Amenity name is required")
    private String amenityName;

    private String description;

    @NotNull(message = "Workspace ID is required")
    private Long workspaceId;

    public AmenityRequestDTO() {}

    public String getAmenityName() { return amenityName; }
    public String getDescription() { return description; }
    public Long getWorkspaceId() { return workspaceId; }

    public void setAmenityName(String amenityName) { this.amenityName = amenityName; }
    public void setDescription(String description) { this.description = description; }
    public void setWorkspaceId(Long workspaceId) { this.workspaceId = workspaceId; }
}
