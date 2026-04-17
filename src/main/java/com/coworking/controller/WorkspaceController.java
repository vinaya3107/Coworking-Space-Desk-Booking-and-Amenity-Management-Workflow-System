package com.coworking.controller;

import com.coworking.dto.request.WorkspaceRequestDTO;
import com.coworking.dto.response.WorkspaceResponseDTO;
import com.coworking.service.WorkspaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    /** POST /api/workspaces — Create workspace */
    @PostMapping
    public ResponseEntity<WorkspaceResponseDTO> createWorkspace(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @Valid @RequestBody WorkspaceRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workspaceService.createWorkspace(requesterId, request));
    }

    /** GET /api/workspaces — Get all workspaces */
    @GetMapping
    public ResponseEntity<List<WorkspaceResponseDTO>> getAllWorkspaces() {
        return ResponseEntity.ok(workspaceService.getAllWorkspaces());
    }

    /** GET /api/workspaces/{id} — Get workspace by ID */
    @GetMapping("/{id}")
    public ResponseEntity<WorkspaceResponseDTO> getWorkspaceById(@PathVariable Long id) {
        return ResponseEntity.ok(workspaceService.toResponseDTO(workspaceService.getWorkspaceEntityById(id)));
    }
}
