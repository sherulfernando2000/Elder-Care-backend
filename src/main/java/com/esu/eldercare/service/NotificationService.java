package com.esu.eldercare.service;

import com.esu.eldercare.dto.NotificationDto;
import com.esu.eldercare.dto.NotificationRequest;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.Notification;
import com.esu.eldercare.model.NotificationCategory;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.NotificationRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Business logic for health notifications.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repo;
    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    private Counter counter() {
        return Counter.builder("eldercare.requests")
                .tag("function", "notification")
                .description("Number of notification requests")
                .register(meterRegistry);
    }

    @Transactional
    public NotificationDto create(NotificationRequest req) {
        counter().increment();
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", req.getUserId()));

        Notification n = Notification.builder()
                .user(user)
                .title(req.getTitle())
                .body(req.getBody())
                .category(req.getCategory())
                .build();

        return NotificationDto.from(repo.save(n));
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listForUser(Long userId) {
        counter().increment();
        return repo.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(NotificationDto::from).toList();
    }

    @Transactional
    public NotificationDto markRead(Long notificationId) {
        counter().increment();
        Notification n = repo.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        n.setRead(true);
        n.setReadAt(OffsetDateTime.now());
        return NotificationDto.from(repo.save(n));
    }

    /** Internal helper used by the seeder and other services. */
    @Transactional
    public void send(User user, String title, String body, NotificationCategory category) {
        Notification n = Notification.builder()
                .user(user)
                .title(title)
                .body(body)
                .category(category)
                .build();
        repo.save(n);
    }
}
