package com.coworking.dto.response;

import com.coworking.enums.DeskStatus;
import com.coworking.enums.DeskType;

import java.time.LocalDateTime;

public class DeskResponseDTO {

    private Long id;
    private String deskNumber;
    private DeskType deskType;
    private DeskStatus status;
    private Long workspaceId;
    private String workspaceName;
    private LocalDateTime createdAt;

    public DeskResponseDTO() {}

    private DeskResponseDTO(Builder b) {
        this.id = b.id; this.deskNumber = b.deskNumber; this.deskType = b.deskType;
        this.status = b.status; this.workspaceId = b.workspaceId;
        this.workspaceName = b.workspaceName; this.createdAt = b.createdAt;
    }

    public Long getId() { return id; }
    public String getDeskNumber() { return deskNumber; }
    public DeskType getDeskType() { return deskType; }
    public DeskStatus getStatus() { return status; }
    public Long getWorkspaceId() { return workspaceId; }
    public String getWorkspaceName() { return workspaceName; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private String deskNumber; private DeskType deskType;
        private DeskStatus status; private Long workspaceId;
        private String workspaceName; private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder deskNumber(String d) { this.deskNumber = d; return this; }
        public Builder deskType(DeskType dt) { this.deskType = dt; return this; }
        public Builder status(DeskStatus s) { this.status = s; return this; }
        public Builder workspaceId(Long wid) { this.workspaceId = wid; return this; }
        public Builder workspaceName(String wn) { this.workspaceName = wn; return this; }
        public Builder createdAt(LocalDateTime c) { this.createdAt = c; return this; }
        public DeskResponseDTO build() { return new DeskResponseDTO(this); }
    }
}
