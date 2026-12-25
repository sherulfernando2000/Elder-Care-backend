package com.esu.eldercare.dto;

import com.esu.eldercare.model.AlertType;
import com.esu.eldercare.model.EmergencyRequest;
import com.esu.eldercare.model.EmergencyStatus;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;

@Data @Builder
public class EmergencyResponseDto {
    private Long id;
    private Long requesterId;
    private AlertType alertType;
    private String location;
    private EmergencyStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime resolvedAt;

    public static EmergencyResponseDto from(EmergencyRequest e) {
        return EmergencyResponseDto.builder()
                .id(e.getId())
                .requesterId(e.getRequester().getId())
                .alertType(e.getAlertType())
                .location(e.getLocation())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .resolvedAt(e.getResolvedAt())
                .build();
    }
}
