package com.esu.eldercare.dto;

import com.esu.eldercare.model.NotificationCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotNull                   private Long userId;
    @NotBlank @Size(max = 200) private String title;
    @NotBlank                  private String body;
    @NotNull                   private NotificationCategory category;
}
