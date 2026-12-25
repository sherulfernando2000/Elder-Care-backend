package com.esu.eldercare.dto;

import com.esu.eldercare.model.PharmacyRequest;
import com.esu.eldercare.model.PharmacyStatus;
import com.esu.eldercare.model.RequestType;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data @Builder
public class PharmacyResponseDto {
    private Long id;
    private Long requesterId;
    private String requesterName;
    private String medicineName;
    private int quantity;
    private RequestType requestType;
    private PharmacyStatus status;
    private String notes;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static PharmacyResponseDto from(PharmacyRequest p) {
        return PharmacyResponseDto.builder()
                .id(p.getId())
                .requesterId(p.getRequester().getId())
                .requesterName(p.getRequester().getFullName())
                .medicineName(p.getMedicineName())
                .quantity(p.getQuantity())
                .requestType(p.getRequestType())
                .status(p.getStatus())
                .notes(p.getNotes())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
