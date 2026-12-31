package com.esu.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Request body for POST /api/auth/login */
@Data
public class LoginRequest {
    @NotBlank private String username;
    @NotBlank private String password;
}
