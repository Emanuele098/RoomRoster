package com.example.ticketpulse.service;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.dto.ReservationRequest;
import com.example.ticketpulse.model.dto.ReservationResponse;
import com.example.ticketpulse.model.entity.*;
import com.example.ticketpulse.repository.EventRepo;
import com.example.ticketpulse.repository.ReservationRepo;
import com.example.ticketpulse.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@AllArgsConstructor
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private ReservationRepo reservationRepo;
    private EventRepo eventRepo;
    private UsersRepo usersRepo;

    private EmailService emailService;
    private PaymentService paymentService;

    private final SeatAvailabilityNotifier notifier;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, Long idu){
        log.info("Richiesta di prenotazione per l'evento {} da parte dell'utente {}", request.getIde(), idu);

        Event event = eventRepo.findByIdForUpdate(request.getIde())
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: " + request.getIde()));


        Users users = usersRepo.findById(idu)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " +idu));

        Reservation reservation = request.toEntity(event,users);
        reservationRepo.save(reservation);

        log.info("Prenotazione confermata: " + reservation.getId());

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findByUsers(Long idu){
        return reservationRepo.findByIdIdu(idu)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findByEvent(Long ide){
        return reservationRepo.findByIdIde(ide)
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(Long ide, Long idu){
        ReservationID id = new ReservationID(ide,idu);

        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La prenotazione effettuata dall'utente "+idu+" per l'evento "+ide+" non è stata trovata"));

        return ReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public void deleteReservation(Long ide, Long idu){
        ReservationID id = new ReservationID(ide,idu);

        log.info("L'utente {} sta eliminando la prenotazione per l'evento {}", idu,ide);

        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La prenotazione effettuata dall'utente "+idu+" per l'evento "+ide+" non è stata trovata"));

        Event event = eventRepo.findByIdForUpdate(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato:" + ide));

        if(!reservation.getUsers().getId().equals(idu)){
            log.warn("L'utente {} ha provato ad eliminare la prenotazione dell' evento {} dell'utente",idu,ide,reservation.getUsers().getId());
            throw new IllegalStateException("Non sei autorizzato ad effettuare questo comando");
        }
        if(reservation.getStatus().equals(PaymentStatus.paid)) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), event.getDate());
            if (days < 14) {
                log.warn("Cancellazione negata per prenotazione {}: solo {} giorni all'evento", id, days);
                emailService.refundRejected(reservation.getUsers().getEmail(), event.getName());
                throw new IllegalStateException(
                        "Non è possibile cancellare la prenotazione a meno di 14 giorni dall'evento");
            }

            if (reservation.getStripeId() != null) {
                try {
                    paymentService.refundPayment(reservation.getStripeId());
                } catch (Exception e) {
                    log.error("Rimborso Stripe fallito per la prenotazione {}: {}", id, e.getMessage());
                    throw new IllegalStateException("Errore durante il rimborso, riprova più tardi");
                }
            }

            event.setAvailableSeats(event.getAvailableSeats() + reservation.getTickets());
            eventRepo.save(event);

            notifier.notify(ide, event.getAvailableSeats());

            emailService.refundApproved(reservation.getUsers().getEmail(), event.getName());
        }

        reservationRepo.delete(reservation);

        log.info("La prenotazione per l'evento {} è stata eliminata dall'utente {}",ide,idu);
    }

    @Transactional
    public ReservationResponse confirmPayment(Long ide, Long idu, String stripeId){
        ReservationID id = new ReservationID(ide,idu);

        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata:" +id));

        Event event = eventRepo.findById(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: "+ide));

        if(event.getAvailableSeats() == 0) throw new IllegalStateException("L'evento "+event.getId()+ " non ha più posti");
        if(event.getAvailableSeats() < reservation.getTickets())
            throw new IllegalStateException("L'evento "+event.getId()+ " non ha il numero sufficiente di posti richiesti dall'utente " +idu);

        event.setAvailableSeats(event.getAvailableSeats() - reservation.getTickets());
        eventRepo.save(event);

        notifier.notify(event.getId(), event.getAvailableSeats());

        log.info("I posti disponibili dell'evento {} sono stati decrementati di {}",event.getId(),reservation.getTickets());

        reservation.setStatus(PaymentStatus.paid);
        reservation.setStripeId(stripeId);
        reservationRepo.save(reservation);

        log.info("Pagamento confermato per la prenotazione all'evento {} da parte dell'utente {}",ide,idu);

        emailService.reservationComplete(reservation.getUsers().getEmail(),event.getName(),event.getId(),reservation.getUsers().getId());

        return ReservationResponse.fromEntity(reservation);
    }
}
