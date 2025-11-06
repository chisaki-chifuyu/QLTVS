package com.example.library.management.auth.dto;

import com.example.library.management.auth.model.BorrowRecord;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BorrowResponse {
    private Long id;
    private Long userId;
    private Long bookId;
    private String bookTitle;
    private String userEmail;
    private LocalDate borrowedDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowRecord.BorrowStatus status;
    private Integer renewalCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
