package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.BorrowRequest;
import com.example.library.management.auth.dto.BorrowResponse;
import com.example.library.management.auth.dto.RenewalRequest;
import com.example.library.management.auth.exception.*;
import com.example.library.management.auth.model.BorrowRecord;
import com.example.library.management.auth.repository.BorrowRecordRepository;
import com.example.library.management.auth.model.Book;
import com.example.library.management.auth.repository.BookRepository;
import
        com.example.library.management.auth.model.User;
import com.example.library.management.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BorrowService {
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;
    @Value("${borrow.max-books:5}")
    private int maxBorrowedBooks;
    @Value("${borrow.default-duration:14}")
    private int defaultDurationDays;
    @Value("${borrow.max-renewals:2}")
    private int maxRenewals;
    @Value("${borrow.renewal-duration:7}")
    private int renewalDurationDays;
    @Transactional
    public BorrowResponse borrowBook(BorrowRequest borrowRequest) {
        Long userId = borrowRequest.getUserId();
        Long bookId = borrowRequest.getBookId();
        int durationDays = borrowRequest.getDurationDays() != null ?
                borrowRequest.getDurationDays() : defaultDurationDays;
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        int borrowedCount = borrowRecordRepository.countByUserIdAndStatus(userId, BorrowRecord.BorrowStatus.BORROWED);
        if (borrowedCount >= maxBorrowedBooks) {
            throw new MaxBorrowLimitException("User has reached the maximum borrow limit of " + maxBorrowedBooks + " books");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException("Book is not available for borrowing");
        }
        borrowRecordRepository.findByUserIdAndBookIdAndStatus(userId, bookId, BorrowRecord.BorrowStatus.BORROWED)
                .ifPresent(record -> {
                    throw new AlreadyBorrowedException("User has already borrowed this book");
                });
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        borrowRecord.setBorrowedDate(LocalDate.now());
        borrowRecord.setDueDate(LocalDate.now().plusDays(durationDays));
        borrowRecord.setStatus(BorrowRecord.BorrowStatus.BORROWED);
        borrowRecord.setRenewalCount(0);
        BorrowRecord savedRecord = borrowRecordRepository.save(borrowRecord);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        return convertToDto(savedRecord);
    }
    @Transactional
    public BorrowResponse returnBook(Long borrowRecordId) {
        BorrowRecord borrowRecord = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));
        if (borrowRecord.getStatus() == BorrowRecord.BorrowStatus.RETURNED) {
            throw new RuntimeException("Book has already been returned");
        }
        borrowRecord.setReturnedDate(LocalDate.now());
        borrowRecord.setStatus(BorrowRecord.BorrowStatus.RETURNED);
        BorrowRecord updatedRecord = borrowRecordRepository.save(borrowRecord);
        Book book = borrowRecord.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        reservationService.fulfillReservation(book.getId());
        return convertToDto(updatedRecord);
    }
    @Transactional
    public BorrowResponse renewBook(RenewalRequest renewalRequest) {
        Long borrowRecordId = renewalRequest.getBorrowRecordId();
        int additionalDays = renewalRequest.getAdditionalDays() != null ?
                renewalRequest.getAdditionalDays() : renewalDurationDays;
        BorrowRecord borrowRecord = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));
        if (borrowRecord.getStatus() != BorrowRecord.BorrowStatus.BORROWED) {
            throw new RuntimeException("Only borrowed books can be renewed");
        }
        if (borrowRecord.getRenewalCount() >= maxRenewals) {
            throw new RuntimeException("Maximum renewals limit reached");
        }
        if (borrowRecord.getDueDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot renew an overdue book");
        }
        boolean isReserved = false;
        if (isReserved) {
            throw new RuntimeException("Cannot renew book, it has been reserved by another user");
        }
        borrowRecord.setDueDate(borrowRecord.getDueDate().plusDays(additionalDays));
        borrowRecord.setRenewalCount(borrowRecord.getRenewalCount() + 1);
        BorrowRecord updatedRecord = borrowRecordRepository.save(borrowRecord);
        return convertToDto(updatedRecord);
    }
    public List<BorrowResponse> getUserBorrowHistory(Long userId) {
        List<BorrowRecord> records = borrowRecordRepository.findByUserId(userId);
        return records.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public List<BorrowResponse> getCurrentBorrows(Long userId) {
        List<BorrowRecord> records = borrowRecordRepository.findByUserIdAndStatus(
                userId, BorrowRecord.BorrowStatus.BORROWED);
        return records.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public List<BorrowResponse> getOverdueRecords() {
        List<BorrowRecord> records = borrowRecordRepository.findOverdueRecords(LocalDate.now());
        return records.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    private BorrowResponse convertToDto(BorrowRecord borrowRecord) {
        BorrowResponse response = new BorrowResponse();
        response.setId(borrowRecord.getId());
        response.setUserId(borrowRecord.getUser().getId());
        response.setBookId(borrowRecord.getBook().getId());
        response.setBookTitle(borrowRecord.getBook().getTitle());
        response.setUserEmail(borrowRecord.getUser().getEmail());
        response.setBorrowedDate(borrowRecord.getBorrowedDate());
        response.setDueDate(borrowRecord.getDueDate());
        response.setReturnDate(borrowRecord.getReturnedDate());
        response.setStatus(borrowRecord.getStatus());
        response.setRenewalCount(borrowRecord.getRenewalCount());
        response.setCreatedAt(borrowRecord.getCreatedAt());
        response.setUpdatedAt(borrowRecord.getUpdatedAt());
        return response;
    }
    @Scheduled(cron = "0 0 0 * * ?")
    public void updateOverdueRecords() {
        List<BorrowRecord> overdueRecords = borrowRecordRepository.findOverdueRecords(LocalDate.now());
        for (BorrowRecord record : overdueRecords) {
            record.setStatus(BorrowRecord.BorrowStatus.OVERDUE);
        }
        borrowRecordRepository.saveAll(overdueRecords);
    }
}
