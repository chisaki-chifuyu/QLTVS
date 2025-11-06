package com.example.library.management.auth.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardStats {
    private Long totalBooks;
    private Long totalUsers;
    private Long activeBorrows;
    private Long overdueBorrows;
    private Long pendingReservations;
    private BigDecimal totalRevenue;
    private BigDecimal outstandingFines;
    private List<PopularBook> popularBooks;
    private List<MonthlyStat> monthlyStats;
    private List<UserActivity> activeUsers;

    @Data
    public static class PopularBook {
        private Long bookId;
        private String title;
        private String author;
        private String isbn;
        private Long borrowCount;
        private Integer availableCopies;
    }
    @Data
    public static class MonthlyStat {
        private String month;
        private Long borrowCount;
        private Long returnCount;
        private Long reservationCount;
        private BigDecimal revenue;
    }
    @Data
    public static class UserActivity {
        private Long userId;
        private String userName;
        private String email;
        private Long borrowCount;
        private Long currentBorrows;
        private BigDecimal totalFines;
    }
}
