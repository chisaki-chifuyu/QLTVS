package com.example.library.management.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RenewalRequest {
    @NotNull(message = "Borrowed record ID is required")
    private Long borrowRecordId;
    private Integer additionalDays = 7;
}
