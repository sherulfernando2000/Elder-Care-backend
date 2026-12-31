package com.esu.eldercare.dto;

import com.esu.eldercare.model.ReminderFrequency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

/** Request body for creating a medicine reminder. */
@Data
public class ReminderRequest {
    @NotBlank @Size(max = 120) private String medicineName;
    @Size(max = 60)            private String dosage;
    @NotNull                   private LocalTime reminderTime;
    @NotNull                   private ReminderFrequency frequency;
    private String notes;
}
