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

    // Crea una nuova prenotazione (richiede autenticazione)
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestBody ReservationRequest request,
            @AuthenticationPrincipal Users user) {
        ReservationResponse response = reservationService.createReservation(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Restituisce le prenotazioni dell'utente autenticato
    @GetMapping("/my-reservations")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(@AuthenticationPrincipal Users user) {
        return ResponseEntity.ok(reservationService.getMyReservations(user.getId()));
    }

    // Dettaglio di una singola prenotazione
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal Users user) {
        return ResponseEntity.ok(reservationService.getById(id, user.getId()));
    }

    // Avvia la sessione di pagamento con Stripe per la caparra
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

    // Conferma il pagamento verificando direttamente la Checkout Session di Stripe
    @PostMapping("/confirm-session")
    public ResponseEntity<ReservationResponse> confirmSession(
            @RequestParam("sessionId") String sessionId,
            @AuthenticationPrincipal Users user) throws Exception {
        Map<String, Object> sessionData = paymentService.verifyAndExtractPaidSession(sessionId, user.getId());
        Long reservationId = (Long) sessionData.get("reservationId");
        String stripeId = (String) sessionData.get("stripeId");
        return ResponseEntity.ok(reservationService.confirmPayment(reservationId, stripeId));
    }
}