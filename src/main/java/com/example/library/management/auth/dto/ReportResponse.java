package com.example.library.management.auth.dto;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class ReportResponse {
    private String reportType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate generatedAt;
    private Long totalBorrows;
    private Long totalReturns;
    private Long totalReservations;
    private BigDecimal totalRevenue;
    private Long newUsers;
    private List<BorrowDetail> borrowDetails;
    private List<FineDetail> fineDetails;
    private Map<String, Long> categoryStats;
    @Data
    public static class BorrowDetail {
        private Long borrowId;
        private String userName;
        private String bookTitle;
        private LocalDate borrowDate;
        private LocalDate dueDate;
        private LocalDate returnDate;
        private String status;
    }
    @Data
    public static class FineDetail {
        private Long fineId;
        private String userName;
        private String bookTitle;
        private BigDecimal amount;
        private String status;
        private LocalDate createdDate;
    }
}