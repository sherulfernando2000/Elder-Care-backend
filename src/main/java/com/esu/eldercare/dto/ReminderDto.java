package com.esu.eldercare.dto;

import com.esu.eldercare.model.Reminder;
import com.esu.eldercare.model.ReminderFrequency;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;
import java.time.OffsetDateTime;

/** DTO returned from reminder endpoints. */
@Data
@Builder
public class ReminderDto {
    private Long id;
    private Long userId;
    private String medicineName;
    private String dosage;
    private LocalTime reminderTime;
    private ReminderFrequency frequency;
    private String notes;
    private boolean taken;
    private OffsetDateTime takenAt;
    private OffsetDateTime createdAt;

    public static ReminderDto from(Reminder r) {
        return ReminderDto.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .medicineName(r.getMedicineName())
                .dosage(r.getDosage())
                .reminderTime(r.getReminderTime())
                .frequency(r.getFrequency())
                .notes(r.getNotes())
                .taken(r.isTaken())
                .takenAt(r.getTakenAt())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
