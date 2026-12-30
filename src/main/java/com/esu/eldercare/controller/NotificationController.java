package com.esu.eldercare.controller;

import com.esu.eldercare.dto.NotificationDto;
import com.esu.eldercare.dto.NotificationRequest;
import com.esu.eldercare.model.User;
import com.esu.eldercare.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for health notifications.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /** Create notification (admin or system). */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationDto> create(@Valid @RequestBody NotificationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.create(req));
    }

    /** List all notifications for the authenticated user. */
    @GetMapping
    public List<NotificationDto> listMine(@AuthenticationPrincipal User user) {
        return notificationService.listForUser(user.getId());
    }

    /** Mark a specific notification as read. */
    @PatchMapping("/{id}/read")
    public NotificationDto markRead(@PathVariable Long id) {
        return notificationService.markRead(id);
    }
}
