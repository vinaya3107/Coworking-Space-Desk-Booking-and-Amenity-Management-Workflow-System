package com.coworking.dto.response;

public class WorkspaceBookingStatsDTO {

    private Long workspaceId;
    private String workspaceName;
    private Long totalBookings;
    private Long confirmedBookings;
    private Long cancelledBookings;

    public WorkspaceBookingStatsDTO() {}

    private WorkspaceBookingStatsDTO(Builder b) {
        this.workspaceId = b.workspaceId; this.workspaceName = b.workspaceName;
        this.totalBookings = b.totalBookings; this.confirmedBookings = b.confirmedBookings;
        this.cancelledBookings = b.cancelledBookings;
    }

    public Long getWorkspaceId() { return workspaceId; }
    public String getWorkspaceName() { return workspaceName; }
    public Long getTotalBookings() { return totalBookings; }
    public Long getConfirmedBookings() { return confirmedBookings; }
    public Long getCancelledBookings() { return cancelledBookings; }

    public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }
    public void setConfirmedBookings(Long confirmedBookings) { this.confirmedBookings = confirmedBookings; }
    public void setCancelledBookings(Long cancelledBookings) { this.cancelledBookings = cancelledBookings; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long workspaceId; private String workspaceName;
        private Long totalBookings = 0L; private Long confirmedBookings = 0L; private Long cancelledBookings = 0L;

        public Builder workspaceId(Long v) { this.workspaceId = v; return this; }
        public Builder workspaceName(String v) { this.workspaceName = v; return this; }
        public Builder totalBookings(Long v) { this.totalBookings = v; return this; }
        public Builder confirmedBookings(Long v) { this.confirmedBookings = v; return this; }
        public Builder cancelledBookings(Long v) { this.cancelledBookings = v; return this; }
        public WorkspaceBookingStatsDTO build() { return new WorkspaceBookingStatsDTO(this); }
    }
}
