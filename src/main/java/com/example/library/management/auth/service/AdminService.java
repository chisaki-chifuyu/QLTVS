package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.DashboardStats;
import com.example.library.management.auth.dto.ReportRequest;
import com.example.library.management.auth.dto.ReportResponse;
import com.example.library.management.auth.model.BorrowRecord;
import com.example.library.management.auth.model.Fine;
import com.example.library.management.auth.model.Reservation;
import com.example.library.management.auth.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class AdminService {
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BorrowRecordRepository borrowRecordRepository;
    @Autowired
    private FineRepository fineRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    public DashboardStats getDashboardStats(){
        DashboardStats stats = new DashboardStats();
        stats.setTotalBooks(bookRepository.count());
        stats.setTotalUsers(userRepository.count());
        stats.setActiveBorrows(borrowRecordRepository.countByStatus(BorrowRecord.BorrowStatus.BORROWED));
        stats.setOverdueBorrows((long) borrowRecordRepository.findOverdueRecords(LocalDate.now()).size());
        stats.setPendingReservations(reservationRepository.countByStatus(Reservation.ReservationStatus.PENDING));
        BigDecimal totalRevenue = fineRepository.calculateTotalRevenue();
        stats.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        BigDecimal outstandingFines = fineRepository.calculateTotalOutstandingRevenue();
        stats.setOutstandingFines(outstandingFines != null ? outstandingFines : BigDecimal.ZERO);
        stats.setPopularBooks(getPopularBooks());
        stats.setMonthlyStats(getMonthlyStats());
        stats.setActiveUsers(getActiveUsers());
        return stats;
    }
    public ReportResponse generateReport(ReportRequest request){
        ReportResponse response = new ReportResponse();
        response.setReportType(request.getReportType().name());
        response.setStartDate(request.getStartDate());
        response.setEndDate(request.getEndDate());
        response.setGeneratedAt(LocalDate.now());
        LocalDateTime startDateTime = request.getStartDate().atStartOfDay();
        LocalDateTime endDateTime = request.getEndDate().atTime(23, 59, 59);
        switch (request.getReportType()){
            case SUMMARY:
                populateSummaryReport(response, startDateTime, endDateTime);
                break;
            case DETAILED:
                populateDetailedReport(response, startDateTime, endDateTime);
                break;
            case FINANCIAL:
                populateFinancialReport(response, startDateTime, endDateTime);
                break;
        }
        return response;
    }
    private List<DashboardStats.PopularBook> getPopularBooks(){
        List<Object[]> results = bookRepository.findPopularBooks(10);
        return results.stream().map(result -> {
            DashboardStats.PopularBook popularBook = new DashboardStats.PopularBook();
            popularBook.setBookId((Long) result[0]);
            popularBook.setTitle((String) result[1]);
            popularBook.setAuthor((String) result[2]);
            popularBook.setIsbn((String) result[3]);
            popularBook.setBorrowCount((Long) result[4]);
            popularBook.setAvailableCopies((Integer) result[5]);
            return popularBook;
        }).collect(Collectors.toList());
    }
    private List<DashboardStats.MonthlyStat> getMonthlyStats(){
        List<DashboardStats.MonthlyStat> monthlyStats = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 6 - 1; i >= 0; i --){
            YearMonth yearMonth = YearMonth.from(now.minusMonths(i));
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            DashboardStats.MonthlyStat stat = new DashboardStats.MonthlyStat();
            stat.setMonth(yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            Long borrowCount = borrowRecordRepository.countByBorrowedDateBetween(startDate, endDate);
            stat.setBorrowCount(borrowCount != null ? borrowCount: 0L);
            Long returnCount = borrowRecordRepository.countByBorrowedDateBetween(startDate, endDate);
            stat.setReturnCount(returnCount != null ? returnCount: 0L);
            Long reservationCount = reservationRepository.countByReservedAtBetween(
                    startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
            stat.setReservationCount(reservationCount != null ? reservationCount: 0L);
            BigDecimal revenue = fineRepository.sumPaidAmountByPaidDateBetween(
                    startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
            stat.setRevenue(revenue !=null ? revenue : BigDecimal.ZERO);
            monthlyStats.add(stat);
        }
        return monthlyStats;
    }
    private List<DashboardStats.UserActivity> getActiveUsers(){
        List<Object[]> results = userRepository.findMostActiveUsers(10);
        return results.stream().map(result -> {
            DashboardStats.UserActivity userActivity = new DashboardStats.UserActivity();
            userActivity.setUserId((Long) result[0]);
            userActivity.setUserName(result[1] + " " + result[2]);
            userActivity.setEmail((String) result[3]);
            userActivity.setBorrowCount((Long) result[4]);
            userActivity.setCurrentBorrows((Long) result[5]);
            userActivity.setTotalFines((BigDecimal) result[6]);
            return userActivity;
        }).collect(Collectors.toList());
    }
    private void populateSummaryReport(ReportResponse response, LocalDateTime start, LocalDateTime end) {
        Long totalBorrows = borrowRecordRepository.countByBorrowedDateBetween(start.toLocalDate(), end.toLocalDate());
        response.setTotalBorrows(totalBorrows != null ? totalBorrows : 0L);
        Long totalReturns = borrowRecordRepository.countByReturnedDateBetween(start.toLocalDate(), end.toLocalDate());
        response.setTotalReturns(totalReturns != null ? totalReturns : 0L);
        Long totalReservations = reservationRepository.countByReservedAtBetween(start, end);
        response.setTotalReservations(totalReservations != null ? totalReservations : 0L);
        BigDecimal totalRevenue = fineRepository.sumPaidAmountByPaidDateBetween(start, end);
        response.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        Long newUsers = userRepository.countByCreatedAtBetween(start, end);
        response.setNewUsers(newUsers != null ? newUsers : 0L);
    }
    private void populateDetailedReport(ReportResponse response, LocalDateTime start, LocalDateTime end){
        List<BorrowRecord> borrows = borrowRecordRepository.findByBorrowedDateBetween(start.toLocalDate(), end.toLocalDate());
        List<ReportResponse.BorrowDetail> borrowDetails = borrows.stream().map(borrow -> {
            ReportResponse.BorrowDetail detail = new ReportResponse.BorrowDetail();
            detail.setBorrowId(borrow.getId());
            detail.setUserName(borrow.getUser().getFirstName() + " " + borrow.getUser().getLastName());
            detail.setBookTitle(borrow.getBook().getTitle());
            detail.setBorrowDate(borrow.getBorrowedDate());
            detail.setDueDate(borrow.getDueDate());
            detail.setReturnDate(borrow.getReturnedDate());
            detail.setStatus(borrow.getStatus().name());
            return detail;
        }).collect(Collectors.toList());
        response.setBorrowDetails(borrowDetails);
        Map<String, Long> categoryStats = new HashMap<>();
        response.setCategoryStats(categoryStats);
    }
    private void populateFinancialReport(ReportResponse response, LocalDateTime start, LocalDateTime end) {
        List<Fine> fines = fineRepository.findByCreatedAtBetween(start, end);
        List<ReportResponse.FineDetail> fineDetails = fines.stream().map(fine -> {
            ReportResponse.FineDetail detail = new ReportResponse.FineDetail();
            detail.setFineId(fine.getId());
            detail.setUserName(fine.getUser().getFirstName() + " " + fine.getUser().getLastName());
            detail.setBookTitle(fine.getBorrowRecord().getBook().getTitle());
            detail.setAmount(fine.getAmount());
            detail.setStatus(fine.getStatus().name());
            detail.setCreatedDate(fine.getCreatedAt().toLocalDate());
            return detail;
        }).collect(Collectors.toList());
        response.setFineDetails(fineDetails);
        populateSummaryReport(response, start, end);
    }
}
