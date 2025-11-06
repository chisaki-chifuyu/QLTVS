package com.example.library.management.auth.controller;

import com.example.library.management.auth.dto.ReservationRequest;
import com.example.library.management.auth.dto.ReservationResponse;
import com.example.library.management.auth.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    @Autowired
    private ReservationService reservationService;
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest reservationRequest) {
        ReservationResponse response = reservationService.createReservation(reservationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long reservationId) {
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationResponse>> getUserReservations(@PathVariable Long userId) {
        List<ReservationResponse> responses = reservationService.getUserReservations(userId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<ReservationResponse>> getBookReservations(@PathVariable Long bookId) {
        List<ReservationResponse> responses = reservationService.getBookReservations(bookId);
        return ResponseEntity.ok(responses);
    }
}