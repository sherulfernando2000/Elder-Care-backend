package com.esu.eldercare.dto;

import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

/** Read-only DTO returned from user-related endpoints. */
@Data
@Builder
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private boolean enabled;
    private OffsetDateTime createdAt;

    public static UserDto from(User u) {
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .role(u.getRole())
                .enabled(u.isEnabled())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
