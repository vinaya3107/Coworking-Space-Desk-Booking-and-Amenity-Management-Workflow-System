package com.coworking.service;

import com.coworking.dto.request.WorkspaceRequestDTO;
import com.coworking.dto.response.WorkspaceResponseDTO;
import com.coworking.entity.Workspace;
import com.coworking.enums.WorkspaceStatus;
import com.coworking.exception.BusinessException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.WorkspaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkspaceService {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceService.class);

    private final WorkspaceRepository workspaceRepository;
    private final UserService userService;

    public WorkspaceService(WorkspaceRepository workspaceRepository, UserService userService) {
        this.workspaceRepository = workspaceRepository;
        this.userService = userService;
    }

    @Transactional
    public WorkspaceResponseDTO createWorkspace(Long requesterId, WorkspaceRequestDTO request) {
        log.info("Creating workspace: {}", request.getWorkspaceName());

        userService.verifyRole(requesterId, com.coworking.enums.UserRole.SPACE_MANAGER, "Only SPACE_MANAGER can create workspace.");

        if (workspaceRepository.existsByWorkspaceName(request.getWorkspaceName())) {
            throw new BusinessException("Workspace with name '" + request.getWorkspaceName() + "' already exists.");
        }

        Workspace workspace = Workspace.builder()
                .workspaceName(request.getWorkspaceName())
                .location(request.getLocation())
                .totalDesks(request.getTotalDesks())
                .availableDesks(request.getTotalDesks())
                .status(WorkspaceStatus.ACTIVE)
                .build();

        Workspace saved = workspaceRepository.save(workspace);
        log.info("Workspace created with id: {}", saved.getId());
        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponseDTO> getAllWorkspaces() {
        return workspaceRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Workspace getWorkspaceEntityById(Long id) {
        return workspaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", id));
    }

    @Transactional
    public void decrementAvailableDesks(Long workspaceId) {
        Workspace workspace = getWorkspaceEntityById(workspaceId);
        if (workspace.getAvailableDesks() <= 0) {
            throw new BusinessException("No available desks in workspace: " + workspace.getWorkspaceName());
        }
        workspace.setAvailableDesks(workspace.getAvailableDesks() - 1);
        workspaceRepository.save(workspace);
    }

    @Transactional
    public void incrementAvailableDesks(Long workspaceId) {
        Workspace workspace = getWorkspaceEntityById(workspaceId);
        workspace.setAvailableDesks(workspace.getAvailableDesks() + 1);
        workspaceRepository.save(workspace);
    }

    public WorkspaceResponseDTO toResponseDTO(Workspace workspace) {
        return WorkspaceResponseDTO.builder()
                .id(workspace.getId())
                .workspaceName(workspace.getWorkspaceName())
                .location(workspace.getLocation())
                .totalDesks(workspace.getTotalDesks())
                .availableDesks(workspace.getAvailableDesks())
                .status(workspace.getStatus())
                .createdAt(workspace.getCreatedAt())
                .build();
    }
}
