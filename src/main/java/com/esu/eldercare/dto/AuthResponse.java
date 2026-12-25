package com.esu.eldercare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/** Response body carrying the JWT token. */
@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private String role;
}
