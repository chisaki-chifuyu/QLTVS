package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.ReservationRequest;
import com.example.library.management.auth.dto.ReservationResponse;
import com.example.library.management.auth.exception.ReservationException;
import com.example.library.management.auth.model.Book;
import com.example.library.management.auth.model.BorrowRecord;
import com.example.library.management.auth.model.Reservation;
import com.example.library.management.auth.model.User;
import com.example.library.management.auth.repository.BookRepository;
import com.example.library.management.auth.repository.BorrowRecordRepository;
import com.example.library.management.auth.repository.ReservationRepository;
import com.example.library.management.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Value("${reservation.max-active:3}")
    private int maxActiveReservations;
    @Value("${reservation.expiry-days:2}")
    private int reservationExpiryDays;
    @Transactional
    public ReservationResponse createReservation(ReservationRequest reservationRequest) {
        Long userId = reservationRequest.getUserId();
        Long bookId = reservationRequest.getBookId();

        // Check if user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ReservationException("User not found"));

        // Check if book exists
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ReservationException("Book not found"));

        // Check if user has reached maximum active reservations
        int activeReservations = reservationRepository.countActiveReservationsByUser(userId);
        if (activeReservations >= maxActiveReservations) {
            throw new ReservationException("User has reached the maximum active reservations limit of " + maxActiveReservations);
        }

        // Check if book is available for borrowing (no need to reserve available books)
        if (book.getAvailableCopies() > 0) {
            throw new ReservationException("Book is available for immediate borrowing, no reservation needed");
        }

        // Check if user has already reserved this book
        reservationRepository.findByUserIdAndBookIdAndStatus(userId, bookId, Reservation.ReservationStatus.PENDING)
                .ifPresent(reservation -> {
                    throw new ReservationException("User has already reserved this book");
                });

        // Check if user has currently borrowed this book
        borrowRecordRepository.findByUserIdAndBookIdAndStatus(userId, bookId, BorrowRecord.BorrowStatus.BORROWED)
                .ifPresent(record -> {
                    throw new ReservationException("User has already borrowed this book");
                });

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus(Reservation.ReservationStatus.PENDING);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setExpiryDate(LocalDateTime.now().plusDays(reservationExpiryDays));
        reservation.setNotified(false);

        Reservation savedReservation = reservationRepository.save(reservation);

        return convertToDto(savedReservation);
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationException("Reservation not found"));

        if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
            throw new ReservationException("Only pending reservations can be cancelled");
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Transactional
    public void fulfillReservation(Long bookId) {
        // Find the earliest pending reservation for this book
        List<Reservation> pendingReservations = reservationRepository.findByBookIdAndStatus(bookId, Reservation.ReservationStatus.PENDING);

        if (!pendingReservations.isEmpty()) {
            Reservation reservation = pendingReservations.get(0); // Get the first reservation (earliest)
            reservation.setStatus(Reservation.ReservationStatus.FULFILLED);
            reservationRepository.save(reservation);

            // TODO: Trigger notification to the user
            // notificationService.sendReservationAvailableNotification(reservation);
        }
    }

    public List<ReservationResponse> getUserReservations(Long userId) {
        List<Reservation> reservations = reservationRepository.findByUserId(userId);
        return reservations.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getBookReservations(Long bookId) {
        List<Reservation> reservations = reservationRepository.findByBookIdAndStatus(bookId, Reservation.ReservationStatus.PENDING);
        return reservations.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Scheduled task to expire old reservations
    @Scheduled(cron = "0 0 0 * * ?") // Run daily at midnight
    @Transactional
    public void expireOldReservations() {
        List<Reservation> expiredReservations = reservationRepository.findExpiredReservations(LocalDateTime.now());

        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(Reservation.ReservationStatus.EXPIRED);
        }

        reservationRepository.saveAll(expiredReservations);
    }

    private ReservationResponse convertToDto(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setUserId(reservation.getUser().getId());
        response.setUserEmail(reservation.getUser().getEmail());
        response.setUserName(reservation.getUser().getFirstName() + " " + reservation.getUser().getLastName());
        response.setBookId(reservation.getBook().getId());
        response.setBookTitle(reservation.getBook().getTitle());
        response.setBookIsbn(reservation.getBook().getIsbn());
        response.setStatus(reservation.getStatus());
        response.setReservedAt(reservation.getReservedAt());
        response.setExpiryDate(reservation.getExpiryDate());
        response.setNotified(reservation.getNotified());
        response.setUpdatedAt(reservation.getUpdatedAt());
        return response;
    }
}

