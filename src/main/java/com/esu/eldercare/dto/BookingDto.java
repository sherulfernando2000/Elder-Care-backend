package com.esu.eldercare.dto;

import com.esu.eldercare.model.Booking;
import com.esu.eldercare.model.BookingStatus;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;

@Data @Builder
public class BookingDto {
    private Long id;
    private Long seniorId;
    private String seniorName;
    private Long caregiverId;
    private String caregiverName;
    private OffsetDateTime scheduledAt;
    private int durationMins;
    private String serviceType;
    private BookingStatus status;
    private String notes;
    private OffsetDateTime createdAt;

    public static BookingDto from(Booking b) {
        return BookingDto.builder()
                .id(b.getId())
                .seniorId(b.getSenior().getId())
                .seniorName(b.getSenior().getFullName())
                .caregiverId(b.getCaregiver().getId())
                .caregiverName(b.getCaregiver().getFullName())
                .scheduledAt(b.getScheduledAt())
                .durationMins(b.getDurationMins())
                .serviceType(b.getServiceType())
                .status(b.getStatus())
                .notes(b.getNotes())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
