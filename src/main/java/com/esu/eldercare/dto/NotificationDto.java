package com.esu.eldercare.dto;

import com.esu.eldercare.model.Notification;
import com.esu.eldercare.model.NotificationCategory;

import lombok.Builder;
import lombok.Data;
import java.time.OffsetDateTime;

@Data @Builder
public class NotificationDto {
    private Long id;
    private Long userId;
    private String title;
    private String body;
    private NotificationCategory category;
    private boolean read;
    private OffsetDateTime readAt;
    private OffsetDateTime createdAt;

    public static NotificationDto from(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .userId(n.getUser().getId())
                .title(n.getTitle())
                .body(n.getBody())
                .category(n.getCategory())
                .read(n.isRead())
                .readAt(n.getReadAt())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
