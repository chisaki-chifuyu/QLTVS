package com.example.library.management.auth.dto;

import com.example.library.management.auth.model.Book;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookResponse {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private Integer publicationYear;
    private String genre;
    private String description;
    private Integer totalCopies;
    private Integer availableCopies;
    private String coverUrl;
    private Book.BookStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}