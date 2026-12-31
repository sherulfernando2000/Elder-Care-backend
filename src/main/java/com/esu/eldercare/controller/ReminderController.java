package com.esu.eldercare.controller;

import com.esu.eldercare.dto.ReminderDto;
import com.esu.eldercare.dto.ReminderRequest;
import com.esu.eldercare.model.User;
import com.esu.eldercare.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for medicine reminders.
 * Seniors manage their own reminders; Caregivers/Admins can view.
 */
@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    /** Create a new reminder for the authenticated user. */
    @PostMapping
    public ResponseEntity<ReminderDto> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ReminderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reminderService.create(user.getId(), req));
    }

    /** List reminders for the authenticated user. */
    @GetMapping
    public List<ReminderDto> listMine(@AuthenticationPrincipal User user) {
        return reminderService.listForUser(user.getId());
    }

    /** List reminders for a specific user (Caregiver/Admin). */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('CAREGIVER','ADMIN')")
    public List<ReminderDto> listForUser(@PathVariable Long userId) {
        return reminderService.listForUser(userId);
    }

    /** Mark a reminder as taken. */
    @PatchMapping("/{id}/taken")
    public ReminderDto markTaken(@PathVariable Long id) {
        return reminderService.markTaken(id);
    }
}
