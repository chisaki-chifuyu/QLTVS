package com.example.library.management.auth.repository;

import com.example.library.management.auth.model.Reservation;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByBookIdAndStatus(Long bookId, Reservation.ReservationStatus status);
    Optional<Reservation> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, Reservation.ReservationStatus status);
    List<Reservation> findByStatus(Reservation.ReservationStatus status);;
    @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING' AND r.expiryDate < :now")
    List<Reservation> findExpiredReservations(@Param("now") LocalDateTime now);
    @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING' AND r.notified = false")
    List<Reservation> findPendingReservationsToNotify();
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user.id = :userId AND r.status = 'PENDING'")
    int countActiveReservationsByUser(@Param("userId") Long userId);
    Long countByStatus(Reservation.ReservationStatus status);
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.reservedAt BETWEEN :start AND :end")
    Long countByReservedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
