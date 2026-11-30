package com.example.roomroster.service;

import com.example.roomroster.exception.ResourceNotFoundException;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
public class ReceptionService {

    private static final Logger log = LoggerFactory.getLogger(ReceptionService.class);

    private final ReservationRepo reservationRepo;
    private final RoomRepo roomRepo;

    @Transactional(readOnly = true)
    public List<ReservationResponse> getTodayArrivals(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        log.info("Recupero arrivi per la data: {}", targetDate);
        return reservationRepo.findTodayArrivals(targetDate, StayStatus.CONFERMATA)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getInHouseGuests() {
        log.info("Recupero ospiti attualmente in struttura (CHECKED_IN)");
        return reservationRepo.findByStayStatus(StayStatus.CHECKED_IN)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getTodayDepartures(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        log.info("Recupero partenze per la data: {}", targetDate);
        return reservationRepo.findTodayDepartures(targetDate, StayStatus.CHECKED_IN)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse findByTicketCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Inserisci un codice voucher o un ID prenotazione");
        }

        String normalized = code.trim().toUpperCase();
        // Supporta formati: "RR-12-101", "RR-RES-12", "#12" oppure "12"
        Matcher matcher = Pattern.compile("^(?:RR-(?:RES-)?)?#?(\\d+)(?:-.*)?$").matcher(normalized);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Formato codice QR non valido. Usa es. RR-12-101 oppure l'ID numerico");
        }

        Long reservationId = Long.parseLong(matcher.group(1));
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Nessuna prenotazione trovata con codice: " + code));

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public ReservationResponse checkIn(Long reservationId) {
        log.info("Esecuzione check-in per prenotazione ID: {}", reservationId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() != StayStatus.CONFERMATA) {
            throw new IllegalStateException("Impossibile effettuare il check-in: lo stato attuale è " + reservation.getStayStatus());
        }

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

    @Transactional
    public CheckOutResponse checkOut(Long reservationId) {
        log.info("Esecuzione check-out per prenotazione ID: {}", reservationId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() != StayStatus.CHECKED_IN) {
            throw new IllegalStateException("Impossibile effettuare il check-out: l'ospite non ha effettuato il check-in");
        }

        reservation.setStayStatus(StayStatus.CHECKED_OUT);

        Room room = reservation.getRoom();
        room.setCleaningStatus(CleaningStatus.DA_PULIRE);
        roomRepo.save(room);

        reservationRepo.save(reservation);

        log.info("Check-out completato per prenotazione ID: {}. Camera {} impostata a DA_PULIRE", reservationId, room.getRoomNumber());
        return CheckOutResponse.fromEntity(reservation);
    }

    @Transactional
    public ReservationResponse settleRemainingBalance(Long reservationId) {
        log.info("Registrazione saldo finale in hotel per prenotazione ID: {}", reservationId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() == StayStatus.CANCELLATA) {
            throw new IllegalStateException("Impossibile registrare un pagamento su una prenotazione cancellata");
        }
        if (reservation.getPaymentStatus() == PaymentStatus.FULLY_PAID) {
            throw new IllegalStateException("Il saldo totale per questa prenotazione risulta già incassato");
        }
        if (reservation.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("La prenotazione è stata rimborsata");
        }

        reservation.setPaymentStatus(PaymentStatus.FULLY_PAID);
        reservationRepo.save(reservation);

        log.info("Saldo completo registrato per prenotazione ID: {}", reservationId);
        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public Room updateCleaningStatus(Long roomId, CleaningStatus newStatus) {
        log.info("Aggiornamento stato pulizia camera ID {} a {}", roomId, newStatus);

        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Camera non trovata con ID: " + roomId));

        room.setCleaningStatus(newStatus);
        return roomRepo.save(room);
    }

    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        return roomRepo.findAll();
    }
}