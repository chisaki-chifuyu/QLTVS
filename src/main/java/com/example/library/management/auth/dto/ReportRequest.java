package com.example.library.management.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ReportRequest {
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    private ReportType reportType = ReportType.SUMMARY;
    public enum ReportType {
        SUMMARY, DETAILED, FINANCIAL
    }
}
