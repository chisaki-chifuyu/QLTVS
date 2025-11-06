package com.example.library.management.auth.repository;

import com.example.library.management.auth.model.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByUserId(Long userId);
    List<Fine> findByUserIdAndStatus(Long userId, Fine.FineStatus status);
    List<Fine> findByStatus(Fine.FineStatus status);
    @Query("SELECT f FROM Fine f WHERE f.borrowRecord.id = :borrowRecordId")
    Optional<Fine> findByBorrowRecordId(@Param("borrowRecordId") Long borrowRecordId);
    @Query("SELECT SUM(f.amount) FROM Fine f WHERE f.user.id = :userId AND f.status = 'OUTSTANDING'")
    BigDecimal calculateTotalOutstandingFineByUser(@Param("userId") Long userId);
    @Query("SELECT SUM(f.amount) FROM Fine f WHERE f.status = 'PAID'")
    BigDecimal calculateTotalPaidRevenue();
    @Query("SELECT SUM(f.amount) FROM Fine f WHERE f.status = 'OUTSTANDING'")
    BigDecimal calculateTotalOutstandingRevenue();
    @Query("SELECT SUM(f.amount) FROM Fine f WHERE f.status = 'PAID' AND f.updatedAt BETWEEN :start AND :end")
    BigDecimal sumPaidAmountByPaidDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    List<Fine> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    @Query("SELECT SUM(f.amount) FROM Fine f WHERE f.status = 'PAID'")
    BigDecimal calculateTotalRevenue();
}
