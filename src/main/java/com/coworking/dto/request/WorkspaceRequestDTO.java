package com.coworking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class WorkspaceRequestDTO {

    @NotBlank(message = "Workspace name is required")
    private String workspaceName;

    @NotBlank(message = "Location is required")
    private String location;

    @Min(value = 1, message = "Total desks must be at least 1")
    private Integer totalDesks;

    public WorkspaceRequestDTO() {}

    public String getWorkspaceName() { return workspaceName; }
    public String getLocation() { return location; }
    public Integer getTotalDesks() { return totalDesks; }

    public void setWorkspaceName(String workspaceName) { this.workspaceName = workspaceName; }
    public void setLocation(String location) { this.location = location; }
    public void setTotalDesks(Integer totalDesks) { this.totalDesks = totalDesks; }
}
