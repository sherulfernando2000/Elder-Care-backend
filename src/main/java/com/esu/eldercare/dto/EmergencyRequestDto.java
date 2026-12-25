package com.esu.eldercare.dto;

import com.esu.eldercare.model.AlertType;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmergencyRequestDto {
    @NotNull private AlertType alertType;
    private String location;        // e.g. "Room 3, Building A"
}
