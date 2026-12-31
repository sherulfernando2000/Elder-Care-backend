package com.esu.eldercare.controller;

import com.esu.eldercare.dto.PharmacyRequestDto;
import com.esu.eldercare.dto.PharmacyResponseDto;
import com.esu.eldercare.model.PharmacyStatus;
import com.esu.eldercare.model.User;
import com.esu.eldercare.service.PharmacyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for pharmacy requests.
 * Seniors/Caregivers create and view own requests; Pharmacy/Admin manage all.
 */
@RestController
@RequestMapping("/api/pharmacy")
@RequiredArgsConstructor
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @PostMapping
    public ResponseEntity<PharmacyResponseDto> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PharmacyRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pharmacyService.create(user.getId(), req));
    }

    @GetMapping("/mine")
    public List<PharmacyResponseDto> listMine(@AuthenticationPrincipal User user) {
        return pharmacyService.listMine(user.getId());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PHARMACY','ADMIN')")
    public List<PharmacyResponseDto> listAll() {
        return pharmacyService.listAll();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('PHARMACY','ADMIN')")
    public PharmacyResponseDto updateStatus(
            @PathVariable Long id,
            @RequestParam PharmacyStatus status) {
        return pharmacyService.updateStatus(id, status);
    }
}
