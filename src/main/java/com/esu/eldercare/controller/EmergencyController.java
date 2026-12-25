package com.esu.eldercare.controller;

import com.esu.eldercare.dto.EmergencyRequestDto;
import com.esu.eldercare.dto.EmergencyResponseDto;
import com.esu.eldercare.model.EmergencyStatus;
import com.esu.eldercare.model.User;
import com.esu.eldercare.service.EmergencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Emergency REST controller.
 * POST /api/emergency – intentionally fast and thin (highest priority path).
 */
@RestController
@RequestMapping("/api/emergency")
@RequiredArgsConstructor
public class EmergencyController {

    private final EmergencyService emergencyService;

    /** Create an emergency alert – fast path, no extra logic. */
    @PostMapping
    public ResponseEntity<EmergencyResponseDto> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody EmergencyRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(emergencyService.create(user.getId(), req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CAREGIVER')")
    public List<EmergencyResponseDto> listAll() {
        return emergencyService.listAll();
    }

    @GetMapping("/mine")
    public List<EmergencyResponseDto> listMine(@AuthenticationPrincipal User user) {
        return emergencyService.listMine(user.getId());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','CAREGIVER')")
    public EmergencyResponseDto updateStatus(
            @PathVariable Long id,
            @RequestParam EmergencyStatus status) {
        return emergencyService.updateStatus(id, status);
    }
}
