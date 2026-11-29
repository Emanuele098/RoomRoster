package com.example.ticketpulse.controller;

import com.example.ticketpulse.model.dto.ReservationRequest;
import com.example.ticketpulse.model.dto.ReservationResponse;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.service.PaymentService;
import com.example.ticketpulse.service.ReservationService;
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

    private ReservationService reservationService;

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@RequestBody ReservationRequest request, @AuthenticationPrincipal Users user){
        ReservationResponse reservationResponse = reservationService.createReservation(request, user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(reservationResponse);
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<List<ReservationResponse>> findByUsers(@AuthenticationPrincipal Users user){
        return ResponseEntity.ok(reservationService.findByUsers(user.getId()));
    }

    @GetMapping("/event/{ide}")
    public ResponseEntity<List<ReservationResponse>> findByEvent(@PathVariable Long ide){
        return ResponseEntity.ok(reservationService.findByEvent(ide));
    }

    @GetMapping("/{ide}/{idu}")
    public ResponseEntity<ReservationResponse> findById(@PathVariable Long ide, @PathVariable Long idu){
        return ResponseEntity.ok(reservationService.findById(ide,idu));
    }

    /*@PutMapping("/pay/{ide}")
    public ResponseEntity<ReservationResponse> confirmPayment(@PathVariable Long ide, @AuthenticationPrincipal Users user){
        return ResponseEntity.ok(reservationService.confirmPayment(ide,user.getId()));
    }*/

    @DeleteMapping("/delete/{ide}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long ide, @AuthenticationPrincipal Users user){
        reservationService.deleteReservation(ide, user.getId());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pay/{ide}/checkout")
    public ResponseEntity<Map<String, String>> checkout(
            @PathVariable Long ide,@AuthenticationPrincipal Users user) throws Exception {
        String url = paymentService.createCheckoutSession(ide, user.getId());
        return ResponseEntity.ok(Map.of("checkoutUrl", url));
    }

}
