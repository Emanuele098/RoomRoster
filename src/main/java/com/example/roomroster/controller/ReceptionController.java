package com.example.roomroster.controller;

import com.example.roomroster.model.dto.CheckOutResponse;
import com.example.roomroster.model.dto.ReservationResponse;
import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.Room;
import com.example.roomroster.service.ReceptionService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reception")
@AllArgsConstructor
public class ReceptionController {

    private final ReceptionService receptionService;

    @GetMapping("/arrivals")
    public ResponseEntity<List<ReservationResponse>> getArrivals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(receptionService.getTodayArrivals(date));
    }

    @GetMapping("/in-house")
    public ResponseEntity<List<ReservationResponse>> getInHouseGuests() {
        return ResponseEntity.ok(receptionService.getInHouseGuests());
    }

    @GetMapping("/departures")
    public ResponseEntity<List<ReservationResponse>> getDepartures(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(receptionService.getTodayDepartures(date));
    }

    @GetMapping("/lookup")
    public ResponseEntity<ReservationResponse> lookupByCode(@RequestParam String code) {
        return ResponseEntity.ok(receptionService.findReservationByCode(code));
    }

    @PostMapping("/check-in/{reservationId}")
    public ResponseEntity<ReservationResponse> checkIn(@PathVariable Long reservationId) {
        return ResponseEntity.ok(receptionService.checkIn(reservationId));
    }

    @PostMapping("/check-out/{reservationId}")
    public ResponseEntity<CheckOutResponse> checkOut(@PathVariable Long reservationId) {
        return ResponseEntity.ok(receptionService.checkOut(reservationId));
    }

    @PostMapping("/settle-balance/{reservationId}")
    public ResponseEntity<ReservationResponse> settleBalance(@PathVariable Long reservationId) {
        return ResponseEntity.ok(receptionService.settleRemainingBalance(reservationId));
    }

    @PutMapping("/rooms/{roomId}/cleaning-status")
    public ResponseEntity<Room> updateCleaningStatus(
            @PathVariable Long roomId,
            @RequestParam CleaningStatus status) {
        return ResponseEntity.ok(receptionService.updateCleaningStatus(roomId, status));
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(receptionService.getAllRooms());
    }
}