package com.coworking.entity;

import com.coworking.enums.DeskStatus;
import com.coworking.enums.DeskType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "desks")
public class Desk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Desk number is required")
    @Column(name = "desk_number", nullable = false)
    private String deskNumber;

    @NotNull(message = "Desk type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "desk_type", nullable = false)
    private DeskType deskType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeskStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Desk() {}

    public Desk(Long id, String deskNumber, DeskType deskType, DeskStatus status,
                Workspace workspace, LocalDateTime createdAt) {
        this.id = id;
        this.deskNumber = deskNumber;
        this.deskType = deskType;
        this.status = status;
        this.workspace = workspace;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = DeskStatus.AVAILABLE;
    }

    // Getters
    public Long getId() { return id; }
    public String getDeskNumber() { return deskNumber; }
    public DeskType getDeskType() { return deskType; }
    public DeskStatus getStatus() { return status; }
    public Workspace getWorkspace() { return workspace; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setDeskNumber(String deskNumber) { this.deskNumber = deskNumber; }
    public void setDeskType(DeskType deskType) { this.deskType = deskType; }
    public void setStatus(DeskStatus status) { this.status = status; }
    public void setWorkspace(Workspace workspace) { this.workspace = workspace; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String deskNumber;
        private DeskType deskType;
        private DeskStatus status;
        private Workspace workspace;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder deskNumber(String deskNumber) { this.deskNumber = deskNumber; return this; }
        public Builder deskType(DeskType deskType) { this.deskType = deskType; return this; }
        public Builder status(DeskStatus status) { this.status = status; return this; }
        public Builder workspace(Workspace workspace) { this.workspace = workspace; return this; }

        public Desk build() {
            return new Desk(id, deskNumber, deskType, status, workspace, null);
        }
    }
}
