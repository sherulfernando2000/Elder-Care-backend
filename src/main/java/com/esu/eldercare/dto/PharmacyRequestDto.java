package com.esu.eldercare.dto;

import com.esu.eldercare.model.RequestType;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PharmacyRequestDto {
    @NotBlank @Size(max = 120) private String medicineName;
    @Min(1) @Max(500)          private int quantity;
    @NotNull                   private RequestType requestType;
    private String notes;
}
