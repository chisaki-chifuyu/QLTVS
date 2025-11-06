package com.example.library.management.auth.repository;

import com.example.library.management.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<com.example.library.management.auth.model.User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query("SELECT u.id, u.firstName, u.lastName, u.email, " +
            "COUNT(br.id) as totalBorrows, " +
            "SUM(CASE WHEN br.status = 'BORROWED' THEN 1 ELSE 0 END) as currentBorrows, " +
            "COALESCE(SUM(f.amount), 0) as totalFines " +
            "FROM User u " +
            "LEFT JOIN BorrowRecord br ON u.id = br.user.id " +
            "LEFT JOIN Fine f ON u.id = f.user.id " +
            "GROUP BY u.id, u.firstName, u.lastName, u.email " +
            "ORDER BY totalBorrows DESC LIMIT :limit")
    List<Object[]> findMostActiveUsers(@Param("limit") int limit);
    Long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
