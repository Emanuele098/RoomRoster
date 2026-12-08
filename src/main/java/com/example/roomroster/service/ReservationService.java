package com.example.roomroster.service;

import com.example.roomroster.exception.ResourceNotFoundException;
import com.example.roomroster.model.dto.ReservationRequest;
import com.example.roomroster.model.dto.ReservationResponse;
import com.example.roomroster.model.entity.*;
import com.example.roomroster.repository.AdditionalServiceRepo;
import com.example.roomroster.repository.ReservationRepo;
import com.example.roomroster.repository.RoomRepo;
import com.example.roomroster.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private ReservationRepo reservationRepo;
    private RoomRepo roomRepo;
    private UsersRepo usersRepo;
    private AdditionalServiceRepo additionalServiceRepo;
    private EmailService emailService;
    private PaymentService paymentService;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, Long userId) {
        log.info("Richiesta creazione prenotazione per camera {} da parte dell'utente {}", request.getRoomId(), userId);

        if (request.getCheckIn() == null || request.getCheckOut() == null) {
            throw new IllegalArgumentException("Le date di check-in e check-out sono obbligatorie");
        }
        if (!request.getCheckIn().isBefore(request.getCheckOut())) {
            throw new IllegalArgumentException("La data di check-in deve precedere la data di check-out");
        }
        if (request.getCheckIn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La data di check-in non può essere nel passato");
        }

        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + userId));

        Room room = roomRepo.findByIdForUpdate(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Camera non trovata con ID: " + request.getRoomId()));

        if (request.getGuestsCount() == null || request.getGuestsCount() <= 0) {
            throw new IllegalArgumentException("Il numero di ospiti deve essere almeno 1");
        }
        if (request.getGuestsCount() > room.getMaxGuests()) {
            throw new IllegalArgumentException("La camera può ospitare al massimo " + room.getMaxGuests() + " ospiti");
        }

        List<Reservation> existingReservations = reservationRepo.findByRoomId(room.getId());
        for (Reservation res : existingReservations) {
            if (res.getStayStatus() != StayStatus.CANCELLATA && res.getStayStatus() != StayStatus.CHECKED_OUT) {
                if (request.getCheckIn().isBefore(res.getCheckOut()) && request.getCheckOut().isAfter(res.getCheckIn())) {
                    throw new IllegalStateException("La camera è già occupata per le date selezionate");
                }
            }
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        float roomCost = nights * room.getPriceForNight();

        List<AdditionalService> extraServices = new ArrayList<>();
        float servicesCost = 0.0f;
        if (request.getServiceIds() != null && !request.getServiceIds().isEmpty()) {
            for (Long serviceId : request.getServiceIds()) {
                AdditionalService service = additionalServiceRepo.findById(serviceId)
                        .orElseThrow(() -> new ResourceNotFoundException("Servizio aggiuntivo non trovato: " + serviceId));
                extraServices.add(service);
                servicesCost += service.calculateCost(nights, request.getGuestsCount());
            }
        }

        float totalPrice = roomCost + servicesCost;
        float depositAmount = Math.round(totalPrice * 0.30f * 100.0f) / 100.0f;

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setCheckIn(request.getCheckIn());
        reservation.setCheckOut(request.getCheckOut());
        reservation.setGuestsCount(request.getGuestsCount());
        reservation.setExtraServices(extraServices);
        reservation.setTotalPrice(totalPrice);
        reservation.setDepositAmount(depositAmount);
        reservation.setPaymentStatus(PaymentStatus.NON_PAGATO);
        reservation.setStayStatus(StayStatus.CONFERMATA);

        reservationRepo.save(reservation);
        log.info("Prenotazione creata con successo con ID: {}", reservation.getId());

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(Long userId) {
        return reservationRepo.findByUserId(userId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(Long reservationId, Long userId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Non sei autorizzato a visualizzare questa prenotazione");
        }

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public void cancelReservation(Long reservationId, Long userId) {
        log.info("Richiesta cancellazione prenotazione {} da parte dell'utente {}", reservationId, userId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Non sei autorizzato ad annullare questa prenotazione");
        }

        if (reservation.getStayStatus() == StayStatus.CANCELLATA) {
            throw new IllegalStateException("La prenotazione è già stata cancellata");
        }

        if (reservation.getStayStatus() == StayStatus.CHECKED_IN || reservation.getStayStatus() == StayStatus.CHECKED_OUT) {
            throw new IllegalStateException("Impossibile cancellare una prenotazione già in corso o completata");
        }

        if ((reservation.getPaymentStatus() == PaymentStatus.PAGATO || reservation.getPaymentStatus() == PaymentStatus.SALDATO)
                && reservation.getStripeId() != null) {
            try {
                paymentService.refundPayment(reservation.getStripeId());
                reservation.setPaymentStatus(PaymentStatus.RIMBORSATO);
                log.info("Rimborso Stripe completato per prenotazione {}", reservationId);
            } catch (Exception e) {
                log.error("Rimborso Stripe fallito per la prenotazione {}: {}", reservationId, e.getMessage());
                throw new IllegalStateException("Errore durante il rimborso della caparra, riprova più tardi");
            }
        }

        reservation.setStayStatus(StayStatus.CANCELLATA);
        reservationRepo.save(reservation);
        emailService.sendCancellationNotice(reservation);
        log.info("Prenotazione {} cancellata con successo", reservationId);
    }

    @Transactional
    public ReservationResponse confirmPayment(Long reservationId, String stripeId) {
        log.info("Conferma pagamento per la prenotazione {} con stripeId {}", reservationId, stripeId);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getPaymentStatus() == PaymentStatus.PAGATO || reservation.getPaymentStatus() == PaymentStatus.SALDATO) {
            return ReservationResponse.fromEntity(reservation);
        }

        reservation.setPaymentStatus(PaymentStatus.PAGATO);
        reservation.setStripeId(stripeId);
        reservationRepo.save(reservation);
        emailService.sendConfirmationNotice(reservation);

        log.info("Stato pagamento aggiornato a PAGATO per la prenotazione {}", reservationId);
        return ReservationResponse.fromEntity(reservation);
    }

    // Pulizia automatica ogni minuto delle prenotazioni NON_PAGATO create da oltre 20 minuti
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cancelExpiredUnpaidReservations() {
        LocalDateTime expirationLimit = LocalDateTime.now().minusMinutes(20);
        List<Reservation> expired = reservationRepo.findByPaymentStatusAndStayStatusAndCreatedAtBefore(
                PaymentStatus.NON_PAGATO,
                StayStatus.CONFERMATA,
                expirationLimit
        );

        for (Reservation res : expired) {
            res.setStayStatus(StayStatus.CANCELLATA);
            reservationRepo.save(res);
            log.info("Prenotazione #{} annullata automaticamente per mancato pagamento entro 20 minuti", res.getId());
        }
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getInHouseGuests() {
        log.info("Recupero ospiti attualmente in struttura (CHECKED_IN)");
        return reservationRepo.findByStayStatus(StayStatus.CHECKED_IN)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }
}