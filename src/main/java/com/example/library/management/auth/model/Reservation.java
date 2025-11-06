package com.example.library.management.auth.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime reservedAt;
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;
    @Column(name = "notified")
    private Boolean notified = false;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    public enum ReservationStatus {
        PENDING, FULFILLED, CANCELLED, EXPIRED
    }
}
