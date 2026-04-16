package com.coworking.repository;

import com.coworking.entity.Workspace;
import com.coworking.enums.WorkspaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {

    // Filter workspaces by status
    List<Workspace> findByStatus(WorkspaceStatus status);

    // Check if workspace name already exists
    boolean existsByWorkspaceName(String workspaceName);
}
