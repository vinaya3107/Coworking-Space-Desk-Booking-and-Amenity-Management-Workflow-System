package com.coworking.dto.request;

import com.coworking.enums.DeskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DeskRequestDTO {

    @NotBlank(message = "Desk number is required")
    private String deskNumber;

    @NotNull(message = "Desk type is required (HOT_DESK, DEDICATED_DESK)")
    private DeskType deskType;

    @NotNull(message = "Workspace ID is required")
    private Long workspaceId;

    public DeskRequestDTO() {}

    public String getDeskNumber() { return deskNumber; }
    public DeskType getDeskType() { return deskType; }
    public Long getWorkspaceId() { return workspaceId; }

    public void setDeskNumber(String deskNumber) { this.deskNumber = deskNumber; }
    public void setDeskType(DeskType deskType) { this.deskType = deskType; }
    public void setWorkspaceId(Long workspaceId) { this.workspaceId = workspaceId; }
}
