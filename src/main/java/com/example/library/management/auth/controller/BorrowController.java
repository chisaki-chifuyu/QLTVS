package com.example.library.management.auth.controller;

import com.example.library.management.auth.dto.BorrowRequest;
import com.example.library.management.auth.dto.BorrowResponse;
import com.example.library.management.auth.dto.RenewalRequest;
import com.example.library.management.auth.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;
    @PostMapping
    public ResponseEntity<BorrowResponse> borrowBook(@Valid @RequestBody BorrowRequest borrowRequest){
        BorrowResponse response = borrowService.borrowBook(borrowRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/return/{borrowRecordId}")
    public ResponseEntity<BorrowResponse> returnBook(@PathVariable Long borrowRecordId) {
        BorrowResponse response = borrowService.returnBook(borrowRecordId);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/renew")
    public ResponseEntity<BorrowResponse> renewBook(@Valid @RequestBody RenewalRequest renewalRequest){
        BorrowResponse response = borrowService.renewBook(renewalRequest);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/user/{userId}/history")
    public ResponseEntity<List<BorrowResponse>> getUserBorrowHistory(@PathVariable Long userId){
        List<BorrowResponse> responses = borrowService.getUserBorrowHistory(userId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/user/{userId}/current")
    public  ResponseEntity<List<BorrowResponse>> getCurrentBorrow(@PathVariable Long userId){
        List<BorrowResponse> responses = borrowService.getCurrentBorrows(userId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowResponse>> getOverdueRecord(){
        List<BorrowResponse> responses = borrowService.getOverdueRecords();
        return ResponseEntity.ok(responses);
    }
}
