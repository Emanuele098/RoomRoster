package com.example.roomroster.service;

import com.example.roomroster.model.dto.CheckOutResponse;
import com.example.roomroster.model.dto.ReservationResponse;
import com.example.roomroster.model.entity.*;
import com.example.roomroster.repository.ReservationRepo;
import com.example.roomroster.repository.RoomRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class ReceptionService {

    private static final Logger log = LoggerFactory.getLogger(ReceptionService.class);

    private final ReservationRepo reservationRepo;
    private final RoomRepo roomRepo;

    // 1. Arrivi del giorno
    @Transactional(readOnly = true)
    public List<ReservationResponse> getTodayArrivals(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        log.info("Recupero arrivi per la data: {}", targetDate);
        return reservationRepo.findTodayArrivals(targetDate, StayStatus.CONFERMATA)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    // 2. Partenze del giorno
    @Transactional(readOnly = true)
    public List<ReservationResponse> getTodayDepartures(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        log.info("Recupero partenze per la data: {}", targetDate);
        return reservationRepo.findTodayDepartures(targetDate, StayStatus.CHECKED_IN)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    // 3. Check-in
    @Transactional
    public ReservationResponse checkIn(Long reservationId) {
        log.info("Esecuzione check-in per prenotazione ID: {}", reservationId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalStateException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() != StayStatus.CONFERMATA) {
            throw new IllegalStateException("Impossibile effettuare il check-in: lo stato attuale è " + reservation.getStayStatus());
        }

        // Controllo se la camera è pulita e pronta per l'ospite
        Room room = reservation.getRoom();
        if (room.getCleaningStatus() != CleaningStatus.PULITA) {
            throw new IllegalStateException("Impossibile effettuare il check-in: la camera " + room.getRoomNumber() +
                    " non è pronta (stato pulizia attuale: " + room.getCleaningStatus() + ")");
        }

        reservation.setStayStatus(StayStatus.CHECKED_IN);
        reservationRepo.save(reservation);

        log.info("Check-in completato con successo per prenotazione ID: {}", reservationId);
        return ReservationResponse.fromEntity(reservation);
    }

    // 4. Check-out
    @Transactional
    public CheckOutResponse checkOut(Long reservationId) {
        log.info("Esecuzione check-out per prenotazione ID: {}", reservationId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalStateException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() != StayStatus.CHECKED_IN) {
            throw new IllegalStateException("Impossibile effettuare il check-out: l'ospite non ha effettuato il check-in");
        }

        // Aggiorna stato soggiorno a CHECKED_OUT
        reservation.setStayStatus(StayStatus.CHECKED_OUT);

        // Imposta automaticamente la camera su DA_PULIRE
        Room room = reservation.getRoom();
        room.setCleaningStatus(CleaningStatus.DA_PULIRE);
        roomRepo.save(room);

        reservationRepo.save(reservation);

        log.info("Check-out completato per prenotazione ID: {}. Camera {} impostata a DA_PULIRE", reservationId, room.getRoomNumber());
        return CheckOutResponse.fromEntity(reservation);
    }

    // 5. Aggiornamento manuale dello stato di pulizia della camera
    @Transactional
    public Room updateCleaningStatus(Long roomId, CleaningStatus newStatus) {
        log.info("Aggiornamento stato pulizia camera ID {} a {}", roomId, newStatus);

        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new IllegalStateException("Camera non trovata con ID: " + roomId));

        room.setCleaningStatus(newStatus);
        return roomRepo.save(room);
    }

    // 6. Elenco di tutte le camere per il monitoraggio della reception
    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        return roomRepo.findAll();
    }
}