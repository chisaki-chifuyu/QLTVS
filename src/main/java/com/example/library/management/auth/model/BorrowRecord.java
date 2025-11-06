package com.example.library.management.auth.model;

import com.example.library.management.auth.model.Book;
import com.example.library.management.auth.model.User;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrow_records")
@Data
public class BorrowRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @Column(name = "borrowed_date", nullable = false)
    private LocalDate borrowedDate;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Column(name = "returned_date")
    private LocalDate returnedDate;
    @Enumerated(EnumType.STRING)
    private BorrowStatus status;
    @Column(name = "renewal_count")
    private Integer renewalCount = 0;
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    public enum BorrowStatus {
        BORROWED, RETURNED, OVERDUE
    }
}
