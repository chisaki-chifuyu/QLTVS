package com.example.library.management.auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BorrowRequest {
    @NotNull(message = "Book ID is required")
    private Long bookId;
    @NotNull(message = "User ID is required")
    private Long userId;
    private Integer durationDays = 14;
}
