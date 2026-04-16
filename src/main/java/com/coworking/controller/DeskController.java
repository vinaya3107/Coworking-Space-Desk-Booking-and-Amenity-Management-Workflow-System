package com.coworking.controller;

import com.coworking.dto.request.DeskRequestDTO;
import com.coworking.dto.response.DeskResponseDTO;
import com.coworking.service.DeskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/desks")
public class DeskController {

    private final DeskService deskService;

    public DeskController(DeskService deskService) {
        this.deskService = deskService;
    }

    /** POST /api/desks — Add a desk to a workspace */
    @PostMapping
    public ResponseEntity<DeskResponseDTO> addDesk(@Valid @RequestBody DeskRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deskService.addDesk(request));
    }

    /** GET /api/desks?workspaceId=1 — Get all desks, optionally filtered by workspace */
    @GetMapping
    public ResponseEntity<List<DeskResponseDTO>> getDesks(@RequestParam(required = false) Long workspaceId) {
        return ResponseEntity.ok(deskService.getDesks(workspaceId));
    }
}
