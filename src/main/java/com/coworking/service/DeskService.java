package com.coworking.service;

import com.coworking.dto.request.DeskRequestDTO;
import com.coworking.dto.response.DeskResponseDTO;
import com.coworking.entity.Desk;
import com.coworking.entity.Workspace;
import com.coworking.enums.DeskStatus;
import com.coworking.exception.BusinessException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.DeskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeskService {

    private static final Logger log = LoggerFactory.getLogger(DeskService.class);

    private final DeskRepository deskRepository;
    private final WorkspaceService workspaceService;

    public DeskService(DeskRepository deskRepository, WorkspaceService workspaceService) {
        this.deskRepository = deskRepository;
        this.workspaceService = workspaceService;
    }

    @Transactional
    public DeskResponseDTO addDesk(DeskRequestDTO request) {
        log.info("Adding desk {} to workspace {}", request.getDeskNumber(), request.getWorkspaceId());

        Workspace workspace = workspaceService.getWorkspaceEntityById(request.getWorkspaceId());

        if (deskRepository.existsByDeskNumberAndWorkspaceId(request.getDeskNumber(), request.getWorkspaceId())) {
            throw new BusinessException("Desk number '" + request.getDeskNumber()
                    + "' already exists in workspace '" + workspace.getWorkspaceName() + "'.");
        }

        Desk desk = Desk.builder()
                .deskNumber(request.getDeskNumber())
                .deskType(request.getDeskType())
                .status(DeskStatus.AVAILABLE)
                .workspace(workspace)
                .build();

        Desk saved = deskRepository.save(desk);

        workspace.setTotalDesks(workspace.getTotalDesks() + 1);
        workspace.setAvailableDesks(workspace.getAvailableDesks() + 1);

        log.info("Desk added with id: {}", saved.getId());
        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<DeskResponseDTO> getDesks(Long workspaceId) {
        List<Desk> desks = (workspaceId != null)
                ? deskRepository.findByWorkspaceId(workspaceId)
                : deskRepository.findAll();

        return desks.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Desk getDeskEntityById(Long id) {
        return deskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Desk", id));
    }

    @Transactional
    public void updateDeskStatus(Long deskId, DeskStatus newStatus) {
        Desk desk = getDeskEntityById(deskId);
        desk.setStatus(newStatus);
        deskRepository.save(desk);
    }

    public DeskResponseDTO toResponseDTO(Desk desk) {
        return DeskResponseDTO.builder()
                .id(desk.getId())
                .deskNumber(desk.getDeskNumber())
                .deskType(desk.getDeskType())
                .status(desk.getStatus())
                .workspaceId(desk.getWorkspace().getId())
                .workspaceName(desk.getWorkspace().getWorkspaceName())
                .createdAt(desk.getCreatedAt())
                .build();
    }
}
