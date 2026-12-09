package com.example.roomroster.controller;

import com.example.roomroster.model.dto.ReservationRequest;
import com.example.roomroster.model.dto.ReservationResponse;
import com.example.roomroster.model.entity.Users;
import com.example.roomroster.service.PaymentService;
import com.example.roomroster.service.ReservationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@AllArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestBody ReservationRequest request,
            @AuthenticationPrincipal Users user) {
        ReservationResponse response = reservationService.createReservation(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(@AuthenticationPrincipal Users user) {
        return ResponseEntity.ok(reservationService.getMyReservations(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal Users user) {
        return ResponseEntity.ok(reservationService.getById(id, user.getId()));
    }

    @PostMapping("/{id}/checkout")
    public ResponseEntity<Map<String, String>> checkout(
            @PathVariable Long id,
            @AuthenticationPrincipal Users user) throws Exception {
        String checkoutUrl = paymentService.createCheckoutSession(id, user.getId());
        return ResponseEntity.ok(Map.of("checkoutUrl", checkoutUrl));
    }

    // Annulla una prenotazione
    @PutMapping("/{id}/cancel")
    public ResponseEntity<String> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal Users user) {
        reservationService.cancelReservation(id, user.getId());
        return ResponseEntity.ok("Prenotazione annullata con successo");
    }
}