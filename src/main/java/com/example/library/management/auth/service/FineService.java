package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.FineResponse;
import com.example.library.management.auth.dto.PaymentRequest;
import com.example.library.management.auth.model.Fine;
import com.example.library.management.auth.repository.FineRepository;
import com.example.library.management.auth.model.BorrowRecord;
import com.example.library.management.auth.repository.BorrowRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FineService {
    @Autowired
    private FineRepository fineRepository;
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Value("${fine.daily-rate:5.00}")
    private BigDecimal dailyFineRate;
    @Value("${fine.max-days:30}")
    private int maxFineDays;
    @Scheduled(cron = "0 0 6 * * ?") // Run daily at 6 AM
    @Transactional
    public void calculateDailyFines() {
        LocalDate today = LocalDate.now();
        List<BorrowRecord> overdueRecords = borrowRecordRepository.findOverdueRecords(today);
        for (BorrowRecord record : overdueRecords) {
            long overdueDays = calculateOverdueDays(record.getDueDate(), today);
            Fine existingFine = fineRepository.findByBorrowRecordId(record.getId())
                    .orElse(null);
            if (existingFine != null) {
                if (existingFine.getStatus() == Fine.FineStatus.OUTSTANDING) {
                    BigDecimal newAmount = calculateFineAmount(overdueDays);
                    existingFine.setAmount(newAmount);
                    existingFine.setOverdueDays((int) overdueDays);
                    fineRepository.save(existingFine);
                }
            } else {
                Fine fine = new Fine();
                fine.setUser(record.getUser());
                fine.setBorrowRecord(record);
                fine.setAmount(calculateFineAmount(overdueDays));
                fine.setStatus(Fine.FineStatus.OUTSTANDING);
                fine.setReason("Overdue book: " + record.getBook().getTitle());
                fine.setOverdueDays((int) overdueDays);
                fineRepository.save(fine);
            }
        }
    }
    @Transactional
    public FineResponse payFine(Long fineId, PaymentRequest paymentRequest) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new RuntimeException("Fine not found"));
        if (fine.getStatus() != Fine.FineStatus.OUTSTANDING) {
            throw new RuntimeException("Fine is already paid or waived");
        }
        if (paymentRequest.getAmount().compareTo(fine.getAmount()) < 0) {
            throw new RuntimeException("Payment amount is less than the fine amount");
        }
        fine.setStatus(Fine.FineStatus.PAID);
        Fine updatedFine = fineRepository.save(fine);
        return convertToDto(updatedFine);
    }
    @Transactional
    public FineResponse waiveFine(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new RuntimeException("Fine not found"));
        if (fine.getStatus() != Fine.FineStatus.OUTSTANDING) {
            throw new RuntimeException("Fine is already paid or waived");
        }
        fine.setStatus(Fine.FineStatus.WAIVED);
        Fine updatedFine = fineRepository.save(fine);
        return convertToDto(updatedFine);
    }
    public List<FineResponse> getUserFines(Long userId) {
        List<Fine> fines = fineRepository.findByUserId(userId);
        return fines.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public List<FineResponse> getOutstandingFines() {
        List<Fine> fines = fineRepository.findByStatus(Fine.FineStatus.OUTSTANDING);
        return fines.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public BigDecimal getUserTotalOutstandingFine(Long userId) {
        BigDecimal total = fineRepository.calculateTotalOutstandingFineByUser(userId);
        return total != null ? total : BigDecimal.ZERO;
    }
    private long calculateOverdueDays(LocalDate dueDate, LocalDate currentDate) {
        return Math.min(java.time.temporal.ChronoUnit.DAYS.between(dueDate, currentDate), maxFineDays);
    }
    private BigDecimal calculateFineAmount(long overdueDays) {
        return dailyFineRate.multiply(BigDecimal.valueOf(overdueDays));
    }
    private FineResponse convertToDto(Fine fine) {
        FineResponse response = new FineResponse();
        response.setId(fine.getId());
        response.setUserId(fine.getUser().getId());
        response.setUserEmail(fine.getUser().getEmail());
        response.setUserName(fine.getUser().getFirstName() + " " + fine.getUser().getLastName());
        response.setBorrowRecordId(fine.getBorrowRecord().getId());
        response.setBookTitle(fine.getBorrowRecord().getBook().getTitle());
        response.setAmount(fine.getAmount());
        response.setStatus(fine.getStatus());
        response.setReason(fine.getReason());
        response.setOverdueDays(fine.getOverdueDays());
        response.setCreatedAt(fine.getCreatedAt());
        response.setUpdatedAt(fine.getUpdatedAt());
        return response;
    }
}