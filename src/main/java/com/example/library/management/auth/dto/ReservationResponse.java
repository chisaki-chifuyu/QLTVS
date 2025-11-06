package com.example.library.management.auth.dto;

import com.example.library.management.auth.model.Reservation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private Reservation.ReservationStatus status;
    private LocalDateTime reservedAt;
    private LocalDateTime expiryDate;
    private Boolean notified;
    private LocalDateTime updatedAt;
}
