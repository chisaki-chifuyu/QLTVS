package com.example.library.management.auth.controller;

import com.example.library.management.auth.dto.FineResponse;
import com.example.library.management.auth.dto.PaymentRequest;
import com.example.library.management.auth.service.FineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
@RestController
@RequestMapping("/api/fines")
public class FineController {
    @Autowired
    private FineService fineService;
    @PostMapping("/{fineId}/pay")
    public ResponseEntity<FineResponse> payFine(@PathVariable Long fineId,
                                                @Valid @RequestBody PaymentRequest paymentRequest) {
        FineResponse response = fineService.payFine(fineId, paymentRequest);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/{fineId}/waive")
    public ResponseEntity<FineResponse> waiveFine(@PathVariable Long fineId) {
        FineResponse response = fineService.waiveFine(fineId);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FineResponse>> getUserFines(@PathVariable Long userId) {
        List<FineResponse> responses = fineService.getUserFines(userId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/outstanding")
    public ResponseEntity<List<FineResponse>> getOutstandingFines() {
        List<FineResponse> responses = fineService.getOutstandingFines();
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/user/{userId}/total-outstanding")
    public ResponseEntity<BigDecimal> getUserTotalOutstandingFine(@PathVariable Long userId) {
        BigDecimal total = fineService.getUserTotalOutstandingFine(userId);
        return ResponseEntity.ok(total);
    }
}
