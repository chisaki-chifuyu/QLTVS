package com.example.library.management.auth.repository;

import com.example.library.management.auth.model.BorrowRecord;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserId(Long userId);
    List<BorrowRecord> findByUserIdAndStatus(Long userId, BorrowRecord.BorrowStatus status);
    Optional<BorrowRecord> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowRecord.BorrowStatus status);
    int countByUserIdAndStatus(Long userId, BorrowRecord.BorrowStatus status);
    @Query("SELECT br FROM BorrowRecord br WHERE br.dueDate < :today AND br.status = 'BORROWED'")
    List<BorrowRecord> findOverdueRecords(@Param("today") LocalDate today);
    List<BorrowRecord> findByBookIdAndStatus(Long bookId, BorrowRecord.BorrowStatus status);
    Long countByStatus(BorrowRecord.BorrowStatus status);
    @Query("SELECT COUNT(br) FROM BorrowRecord br WHERE br.borrowedDate BETWEEN :start AND :end")
    Long countByBorrowedDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("SELECT COUNT(br) FROM BorrowRecord br WHERE br.returnedDate BETWEEN :start AND :end")
    Long countByReturnedDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
    List<BorrowRecord> findByBorrowedDateBetween(LocalDate start, LocalDate end);
}
