package com.example.library.management.auth.service;

import com.example.library.management.auth.dto.BookRequest;
import com.example.library.management.auth.dto.BookResponse;
import com.example.library.management.auth.model.Book;
import com.example.library.management.auth.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@CacheConfig(cacheNames = "book")
public class BookService {
    private final BookRepository bookRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final FileStorageService fileStorageService;
    @Autowired
    public BookService(BookRepository bookRepository,
                       RedisTemplate<String, Object> redisTemplate,
                       FileStorageService fileStorageService) {
        this.bookRepository = bookRepository;
        this.redisTemplate = redisTemplate;
        this.fileStorageService = fileStorageService;
    }
    @Cacheable(key = "#id")
    public BookResponse getBookById(Long id) {
        Object cachedBook = redisTemplate.opsForValue().get("books:" + id);
        if (cachedBook instanceof Book) {
            return convertToDto((Book) cachedBook);
        }
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        redisTemplate.opsForValue().set("books:" + id, book);
        return convertToDto(book);
    }
    @CacheEvict(allEntries = true)
    public BookResponse createBook(BookRequest bookRequest) {
        if (bookRepository.findByIsbn(bookRequest.getIsbn()).isPresent()) {
            throw new RuntimeException("ISBN already exists");
        }
        Book book = convertToEntity(bookRequest);
        book.setAvailableCopies(bookRequest.getTotalCopies());
        book.setStatus(Book.BookStatus.AVAILABLE);
        Book savedBook = bookRepository.save(book);
        return convertToDto(savedBook);
    }
    @CacheEvict(key = "#id")
    public BookResponse updateBook(Long id, BookRequest bookRequest) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        if (!book.getIsbn().equals(bookRequest.getIsbn()) &&
                bookRepository.findByIsbn(bookRequest.getIsbn()).isPresent()) {
            throw new RuntimeException("ISBN already exists");
        }
        book.setIsbn(bookRequest.getIsbn());
        book.setTitle(bookRequest.getTitle());
        book.setAuthor(bookRequest.getAuthor());
        book.setPublicationYear(bookRequest.getPublicationYear());
        book.setGenre(bookRequest.getGenre());
        book.setDescription(bookRequest.getDescription());
        if (!book.getTotalCopies().equals(bookRequest.getTotalCopies())) {
            int difference = bookRequest.getTotalCopies() - book.getTotalCopies();
            book.setTotalCopies(bookRequest.getTotalCopies());
            book.setAvailableCopies(book.getAvailableCopies() + difference);
        }
        Book updatedBook = bookRepository.save(book);
        redisTemplate.opsForValue().set("books:" + id, updatedBook);
        return convertToDto(updatedBook);
    }
    @CacheEvict(key = "#id")
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        bookRepository.delete(book);
        redisTemplate.delete("books:" + id);
    }
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public String uploadCover(Long bookId, MultipartFile file) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        String coverUrl = fileStorageService.uploadFile(file);
        book.setCoverUrl(coverUrl);
        bookRepository.save(book);
        redisTemplate.opsForValue().set("books:" + bookId, book);
        return coverUrl;
    }
    private BookResponse convertToDto(Book book) {
        BookResponse response = new BookResponse();
        response.setId(book.getId());
        response.setIsbn(book.getIsbn());
        response.setTitle(book.getTitle());
        response.setAuthor(book.getAuthor());
        response.setPublicationYear(book.getPublicationYear());
        response.setGenre(book.getGenre());
        response.setDescription(book.getDescription());
        response.setTotalCopies(book.getTotalCopies());
        response.setAvailableCopies(book.getAvailableCopies());
        response.setCoverUrl(book.getCoverUrl());
        response.setStatus(book.getStatus());
        response.setCreatedAt(book.getCreatedAt());
        response.setUpdatedAt(book.getUpdatedAt());
        return response;
    }
    private Book convertToEntity(BookRequest request) {
        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublicationYear(request.getPublicationYear());
        book.setGenre(request.getGenre());
        book.setDescription(request.getDescription());
        book.setTotalCopies(request.getTotalCopies());
        return book;
    }
}

