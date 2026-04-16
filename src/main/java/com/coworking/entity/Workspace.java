package com.coworking.entity;

import com.coworking.enums.WorkspaceStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "workspaces")
public class Workspace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Workspace name is required")
    @Column(name = "workspace_name", nullable = false)
    private String workspaceName;

    @Column(nullable = false)
    private String location;

    @Min(value = 1, message = "Total desks must be at least 1")
    @Column(name = "total_desks", nullable = false)
    private Integer totalDesks;

    @Column(name = "available_desks", nullable = false)
    private Integer availableDesks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkspaceStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Workspace() {}

    public Workspace(Long id, String workspaceName, String location, Integer totalDesks,
                     Integer availableDesks, WorkspaceStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.workspaceName = workspaceName;
        this.location = location;
        this.totalDesks = totalDesks;
        this.availableDesks = availableDesks;
        this.status = status;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = WorkspaceStatus.ACTIVE;
        if (this.availableDesks == null) this.availableDesks = this.totalDesks;
    }

    // Getters
    public Long getId() { return id; }
    public String getWorkspaceName() { return workspaceName; }
    public String getLocation() { return location; }
    public Integer getTotalDesks() { return totalDesks; }
    public Integer getAvailableDesks() { return availableDesks; }
    public WorkspaceStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setWorkspaceName(String workspaceName) { this.workspaceName = workspaceName; }
    public void setLocation(String location) { this.location = location; }
    public void setTotalDesks(Integer totalDesks) { this.totalDesks = totalDesks; }
    public void setAvailableDesks(Integer availableDesks) { this.availableDesks = availableDesks; }
    public void setStatus(WorkspaceStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String workspaceName;
        private String location;
        private Integer totalDesks;
        private Integer availableDesks;
        private WorkspaceStatus status;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder workspaceName(String workspaceName) { this.workspaceName = workspaceName; return this; }
        public Builder location(String location) { this.location = location; return this; }
        public Builder totalDesks(Integer totalDesks) { this.totalDesks = totalDesks; return this; }
        public Builder availableDesks(Integer availableDesks) { this.availableDesks = availableDesks; return this; }
        public Builder status(WorkspaceStatus status) { this.status = status; return this; }

        public Workspace build() {
            return new Workspace(id, workspaceName, location, totalDesks, availableDesks, status, createdAt);
        }
    }
}
