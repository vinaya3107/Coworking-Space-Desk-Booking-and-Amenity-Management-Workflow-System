package com.coworking.repository;

import com.coworking.entity.Desk;
import com.coworking.enums.DeskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeskRepository extends JpaRepository<Desk, Long> {

    // Get all desks for a specific workspace
    List<Desk> findByWorkspaceId(Long workspaceId);

    // Get desks by status within a workspace
    List<Desk> findByWorkspaceIdAndStatus(Long workspaceId, DeskStatus status);

    // Count available desks by workspace
    long countByWorkspaceIdAndStatus(Long workspaceId, DeskStatus status);

    // Check duplicate desk number in same workspace
    boolean existsByDeskNumberAndWorkspaceId(String deskNumber, Long workspaceId);

    // JPQL join query: fetch desk along with its workspace info
    @Query("SELECT d FROM Desk d JOIN FETCH d.workspace w WHERE d.id = :deskId")
    Desk findDeskWithWorkspace(@Param("deskId") Long deskId);
}
