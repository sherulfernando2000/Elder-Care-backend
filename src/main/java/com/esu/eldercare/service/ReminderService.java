package com.esu.eldercare.service;

import com.esu.eldercare.dto.ReminderDto;
import com.esu.eldercare.dto.ReminderRequest;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.Reminder;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.ReminderRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Business logic for medicine reminders.
 * Increments a Micrometer counter on each operation for research metrics.
 */
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    private Counter requestCounter() {
        return Counter.builder("eldercare.requests")
                .tag("function", "reminder")
                .description("Number of reminder requests")
                .register(meterRegistry);
    }

    @Transactional
    public ReminderDto create(Long userId, ReminderRequest req) {
        requestCounter().increment();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Reminder reminder = Reminder.builder()
                .user(user)
                .medicineName(req.getMedicineName())
                .dosage(req.getDosage())
                .reminderTime(req.getReminderTime())
                .frequency(req.getFrequency())
                .notes(req.getNotes())
                .build();

        return ReminderDto.from(reminderRepository.save(reminder));
    }

    @Transactional(readOnly = true)
    public List<ReminderDto> listForUser(Long userId) {
        requestCounter().increment();
        return reminderRepository
                .findByUserIdOrderByReminderTimeAsc(userId)
                .stream().map(ReminderDto::from).toList();
    }

    @Transactional
    public ReminderDto markTaken(Long reminderId) {
        requestCounter().increment();
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", reminderId));
        reminder.setTaken(true);
        reminder.setTakenAt(OffsetDateTime.now());
        return ReminderDto.from(reminderRepository.save(reminder));
    }
}
