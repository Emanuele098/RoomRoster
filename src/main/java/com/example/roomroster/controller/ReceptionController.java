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

    // 1. Arrivi del giorno (es. ?date=2026-12-01 oppure default oggi)
    @GetMapping("/arrivals")
    public ResponseEntity<List<ReservationResponse>> getArrivals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(receptionService.getTodayArrivals(date));
    }

    // 2. Partenze del giorno
    @GetMapping("/departures")
    public ResponseEntity<List<ReservationResponse>> getDepartures(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(receptionService.getTodayDepartures(date));
    }

    // 3. Esegui Check-in
    @PostMapping("/check-in/{reservationId}")
    public ResponseEntity<ReservationResponse> checkIn(@PathVariable Long reservationId) {
        return ResponseEntity.ok(receptionService.checkIn(reservationId));
    }

    // 4. Esegui Check-out
    @PostMapping("/check-out/{reservationId}")
    public ResponseEntity<CheckOutResponse> checkOut(@PathVariable Long reservationId) {
        return ResponseEntity.ok(receptionService.checkOut(reservationId));
    }

    // 5. Aggiorna stato pulizia camera (es. ?status=PULITA / IN_PULIZIA / DA_PULIRE)
    @PutMapping("/rooms/{roomId}/cleaning-status")
    public ResponseEntity<Room> updateCleaningStatus(
            @PathVariable Long roomId,
            @RequestParam CleaningStatus status) {
        return ResponseEntity.ok(receptionService.updateCleaningStatus(roomId, status));
    }

    // 6. Elenco completo di tutte le camere e loro stato pulizia
    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(receptionService.getAllRooms());
    }
}