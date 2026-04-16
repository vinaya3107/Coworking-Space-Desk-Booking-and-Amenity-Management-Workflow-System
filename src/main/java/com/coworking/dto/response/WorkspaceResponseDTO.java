package com.coworking.dto.response;

import com.coworking.enums.WorkspaceStatus;

import java.time.LocalDateTime;

public class WorkspaceResponseDTO {

    private Long id;
    private String workspaceName;
    private String location;
    private Integer totalDesks;
    private Integer availableDesks;
    private WorkspaceStatus status;
    private LocalDateTime createdAt;

    public WorkspaceResponseDTO() {}

    private WorkspaceResponseDTO(Builder b) {
        this.id = b.id; this.workspaceName = b.workspaceName; this.location = b.location;
        this.totalDesks = b.totalDesks; this.availableDesks = b.availableDesks;
        this.status = b.status; this.createdAt = b.createdAt;
    }

    public Long getId() { return id; }
    public String getWorkspaceName() { return workspaceName; }
    public String getLocation() { return location; }
    public Integer getTotalDesks() { return totalDesks; }
    public Integer getAvailableDesks() { return availableDesks; }
    public WorkspaceStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id; private String workspaceName; private String location;
        private Integer totalDesks; private Integer availableDesks;
        private WorkspaceStatus status; private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder workspaceName(String w) { this.workspaceName = w; return this; }
        public Builder location(String l) { this.location = l; return this; }
        public Builder totalDesks(Integer t) { this.totalDesks = t; return this; }
        public Builder availableDesks(Integer a) { this.availableDesks = a; return this; }
        public Builder status(WorkspaceStatus s) { this.status = s; return this; }
        public Builder createdAt(LocalDateTime c) { this.createdAt = c; return this; }
        public WorkspaceResponseDTO build() { return new WorkspaceResponseDTO(this); }
    }
}
