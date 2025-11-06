package com.example.library.management.auth.dto;

import com.example.library.management.auth.model.Fine;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FineResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private Long borrowRecordId;
    private String bookTitle;
    private BigDecimal amount;
    private Fine.FineStatus status;
    private String reason;
    private Integer overdueDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
