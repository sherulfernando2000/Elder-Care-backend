package com.esu.eldercare.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class BookingRequest {
    @NotNull                private Long caregiverId;
    @NotNull                private OffsetDateTime scheduledAt;
    @Min(15) @Max(480)      private int durationMins = 60;
    @NotBlank @Size(max=60) private String serviceType;
    private String notes;
}
