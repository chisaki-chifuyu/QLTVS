package com.example.library.management.auth.repository;


import com.example.library.management.auth.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByTitleContainingIgnoreCase(String title);
    @Query("SELECT b FROM Book b WHERE b.status = 'AVAILABLE' AND b.availableCopies > 0")
    List<Book> findAvailableBooks();
    @Query("SELECT b FROM Book b WHERE b.publicationYear BETWEEN :startYear AND :endYear")
    List<Book> findByPublicationYearBetween(@Param("startYear") Integer startYear,
                                            @Param("endYear") Integer endYear);
    @Query("SELECT b.id, b.title, b.author, b.isbn, COUNT(br.id) as borrowCount, b.availableCopies " +
            "FROM Book b LEFT JOIN BorrowRecord br ON b.id = br.book.id " +
            "GROUP BY b.id, b.title, b.author, b.isbn, b.availableCopies " +
            "ORDER BY borrowCount DESC LIMIT :limit")
    List<Object[]> findPopularBooks(@Param("limit") int limit);
}
