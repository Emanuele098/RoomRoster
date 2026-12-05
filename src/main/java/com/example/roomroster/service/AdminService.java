package com.example.roomroster.service;

import com.example.roomroster.exception.ResourceNotFoundException;
import com.example.roomroster.model.dto.*;
import com.example.roomroster.model.entity.*;
import com.example.roomroster.repository.AdditionalServiceRepo;
import com.example.roomroster.repository.ReservationRepo;
import com.example.roomroster.repository.RoomRepo;
import com.example.roomroster.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@AllArgsConstructor
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final UsersRepo usersRepo;
    private final RoomRepo roomRepo;
    private final ReservationRepo reservationRepo;
    private final AdditionalServiceRepo additionalServiceRepo;
    private final PaymentService paymentService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    // ==================== GESTIONE UTENTI & STAFF ====================

    @Transactional(readOnly = true)
    public List<UsersResponse> getAllUsers() {
        return usersRepo.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(UsersResponse::fromEntity)
                .toList();
    }

    @Transactional
    public UsersResponse createReceptionist(Register request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getSurname() == null || request.getSurname().isBlank()) {
            throw new IllegalArgumentException("Nome e cognome sono obbligatori");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("La password è obbligatoria per creare un receptionist");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (usersRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Esiste già un account registrato con questa email");
        }

        Users receptionist = new Users();
        receptionist.setName(request.getName().trim());
        receptionist.setSurname(request.getSurname().trim());
        receptionist.setEmail(normalizedEmail);
        receptionist.setPassword(passwordEncoder.encode(request.getPassword()));
        receptionist.setRole(Role.RECEPTIONIST);

        usersRepo.save(receptionist);
        log.info("Nuovo profilo Receptionist creato dall'amministratore: {}", normalizedEmail);
        return UsersResponse.fromEntity(receptionist);
    }

    @Transactional
    public UsersResponse updateUser(Long userId, Register request, Long currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new IllegalStateException("Non puoi modificare il tuo stesso account da questa sezione");
        }

        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + userId));

        if (user.getRole() == Role.AMMINISTRATORE) {
            throw new IllegalStateException("Non puoi modificare il profilo di un altro amministratore");
        }

        if (request.getName() == null || request.getName().isBlank()
                || request.getSurname() == null || request.getSurname().isBlank()) {
            throw new IllegalArgumentException("Nome e cognome sono obbligatori");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && usersRepo.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Esiste già un altro utente con questa email");
        }

        user.setName(request.getName().trim());
        user.setSurname(request.getSurname().trim());
        user.setEmail(normalizedEmail);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        usersRepo.save(user);
        log.info("Profilo utente {} ({}) aggiornato dall'amministratore", userId, user.getRole());
        return UsersResponse.fromEntity(user);
    }

    @Transactional
    public UsersResponse updateUserRole(Long userId, Role newRole, Long currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new IllegalStateException("Non puoi modificare il tuo stesso ruolo di amministratore");
        }
        if (newRole == Role.AMMINISTRATORE) {
            throw new IllegalStateException("Non è consentito assegnare il ruolo AMMINISTRATORE da questa interfaccia");
        }

        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + userId));

        if (user.getRole() == Role.AMMINISTRATORE) {
            throw new IllegalStateException("Non puoi modificare il ruolo di un altro amministratore");
        }

        user.setRole(newRole);
        usersRepo.save(user);
        return UsersResponse.fromEntity(user);
    }

    @Transactional
    public void deleteUser(Long userId, Long currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new IllegalStateException("Non puoi eliminare il tuo stesso account amministratore");
        }

        Users user = usersRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + userId));

        if (user.getRole() == Role.AMMINISTRATORE) {
            throw new IllegalStateException("Non puoi eliminare un altro amministratore");
        }

        boolean hasActiveReservations = reservationRepo.findByUserId(userId).stream()
                .anyMatch(r -> r.getStayStatus() == StayStatus.CONFERMATA || r.getStayStatus() == StayStatus.CHECKED_IN);

        if (hasActiveReservations) {
            throw new IllegalStateException("Impossibile eliminare l'utente: ha prenotazioni attive o in corso");
        }

        reservationRepo.deleteAll(reservationRepo.findByUserId(userId));
        usersRepo.delete(user);
    }

    // ==================== GESTIONE CAMERE ====================

    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        return roomRepo.findAll();
    }

    @Transactional
    public Room createRoom(RoomRequest request) {
        if (request.getRoomNumber() == null || request.getRoomNumber().isBlank()) {
            throw new IllegalArgumentException("Il numero camera è obbligatorio");
        }
        if (roomRepo.existsByRoomNumber(request.getRoomNumber().trim())) {
            throw new IllegalStateException("Esiste già una camera con il numero " + request.getRoomNumber());
        }
        if (request.getPriceForNight() == null || request.getPriceForNight() <= 0) {
            throw new IllegalArgumentException("Il prezzo per notte deve essere maggiore di zero");
        }
        if (request.getMaxGuests() == null || request.getMaxGuests() <= 0) {
            throw new IllegalArgumentException("Il numero massimo di ospiti deve essere almeno 1");
        }

        Room room = new Room(
                request.getRoomNumber().trim(),
                request.getType(),
                request.getPriceForNight(),
                request.getMaxGuests(),
                CleaningStatus.PULITA,
                request.getDescription()
        );
        return roomRepo.save(room);
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Camera non trovata: " + roomId));

        if (!reservationRepo.findByRoomId(roomId).isEmpty()) {
            throw new IllegalStateException("Impossibile eliminare la camera: ha già delle prenotazioni associate");
        }

        roomRepo.delete(room);
    }

    // ==================== GESTIONE SERVIZI EXTRA ====================

    @Transactional(readOnly = true)
    public List<AdditionalService> getAllServices() {
        return additionalServiceRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional
    public AdditionalService createService(AdditionalServiceRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Il nome del servizio è obbligatorio");
        }
        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new IllegalArgumentException("Il prezzo deve essere maggiore di zero");
        }

        AdditionalService service = new AdditionalService(
                request.getName().trim(),
                request.getPrice(),
                request.getPricingType() != null ? request.getPricingType() : ServicePricingType.PER_NOTTE,
                request.getDescription() != null ? request.getDescription().trim() : ""
        );
        return additionalServiceRepo.save(service);
    }

    @Transactional
    public AdditionalService updateService(Long serviceId, AdditionalServiceRequest request) {
        AdditionalService service = additionalServiceRepo.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Servizio extra non trovato: " + serviceId));

        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Il nome del servizio è obbligatorio");
        }
        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new IllegalArgumentException("Il prezzo deve essere maggiore di zero");
        }

        service.setName(request.getName().trim());
        service.setPrice(request.getPrice());
        service.setPricingType(request.getPricingType() != null ? request.getPricingType() : ServicePricingType.PER_NOTTE);
        service.setDescription(request.getDescription() != null ? request.getDescription().trim() : "");

        return additionalServiceRepo.save(service);
    }

    @Transactional
    public void deleteService(Long serviceId) {
        AdditionalService service = additionalServiceRepo.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Servizio extra non trovato: " + serviceId));

        if (reservationRepo.existsByExtraServiceId(serviceId)) {
            throw new IllegalStateException("Impossibile eliminare il servizio: è già associato a una o più prenotazioni");
        }

        additionalServiceRepo.delete(service);
    }

    @Transactional
    public Room updateRoom(Long roomId, RoomRequest request) {
        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Camera non trovata: " + roomId));

        if (request.getRoomNumber() == null || request.getRoomNumber().isBlank()) {
            throw new IllegalArgumentException("Il numero camera è obbligatorio");
        }
        String normalizedNumber = request.getRoomNumber().trim();
        if (!room.getRoomNumber().equalsIgnoreCase(normalizedNumber) && roomRepo.existsByRoomNumber(normalizedNumber)) {
            throw new IllegalStateException("Esiste già una camera con il numero " + normalizedNumber);
        }
        if (request.getType() == null) {
            throw new IllegalArgumentException("La tipologia della camera è obbligatoria");
        }
        if (request.getPriceForNight() == null || request.getPriceForNight() <= 0) {
            throw new IllegalArgumentException("Il prezzo per notte deve essere maggiore di zero");
        }
        if (request.getMaxGuests() == null || request.getMaxGuests() <= 0) {
            throw new IllegalArgumentException("Il numero massimo di ospiti deve essere almeno 1");
        }

        room.setRoomNumber(normalizedNumber);
        room.setType(request.getType());
        room.setPriceForNight(request.getPriceForNight());
        room.setMaxGuests(request.getMaxGuests());
        room.setDescription(request.getDescription() != null ? request.getDescription().trim() : "");

        return roomRepo.save(room);
    }

    // ==================== GESTIONE PRENOTAZIONI ====================

    @Transactional(readOnly = true)
    public List<AdminReservationResponse> getAllReservations() {
        return reservationRepo.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(AdminReservationResponse::fromEntity)
                .toList();
    }

    @Transactional
    public AdminReservationResponse updateReservationByAdmin(Long reservationId, AdminReservationUpdateRequest request) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() == StayStatus.CANCELLATA || reservation.getStayStatus() == StayStatus.CHECKED_OUT) {
            throw new IllegalStateException("Non puoi modificare una prenotazione già cancellata o conclusa");
        }
        if (request.getCheckIn() == null || request.getCheckOut() == null) {
            throw new IllegalArgumentException("Le date di check-in e check-out sono obbligatorie");
        }
        if (!request.getCheckIn().isBefore(request.getCheckOut())) {
            throw new IllegalArgumentException("La data di check-in deve precedere la data di check-out");
        }
        if (request.getGuestsCount() == null || request.getGuestsCount() <= 0) {
            throw new IllegalArgumentException("Il numero di ospiti deve essere almeno 1");
        }

        Room targetRoom = roomRepo.findByIdForUpdate(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Camera non trovata: " + request.getRoomId()));

        if (request.getGuestsCount() > targetRoom.getMaxGuests()) {
            throw new IllegalArgumentException("La camera " + targetRoom.getRoomNumber() + " ospita al massimo " + targetRoom.getMaxGuests() + " ospiti");
        }

        List<Reservation> roomReservations = reservationRepo.findByRoomId(targetRoom.getId());
        for (Reservation existing : roomReservations) {
            if (!existing.getId().equals(reservationId)
                    && existing.getStayStatus() != StayStatus.CANCELLATA
                    && existing.getStayStatus() != StayStatus.CHECKED_OUT) {
                if (request.getCheckIn().isBefore(existing.getCheckOut()) && request.getCheckOut().isAfter(existing.getCheckIn())) {
                    throw new IllegalStateException("La camera " + targetRoom.getRoomNumber() + " è già occupata nelle date selezionate");
                }
            }
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        float roomCost = nights * targetRoom.getPriceForNight();

        float servicesCost = 0.0f;
        if (reservation.getExtraServices() != null) {
            for (AdditionalService s : reservation.getExtraServices()) {
                servicesCost += s.calculateCost(nights, request.getGuestsCount());
            }
        }

        float newTotalPrice = roomCost + servicesCost;
        float newDepositAmount = Math.round(newTotalPrice * 0.30f * 100.0f) / 100.0f;

        reservation.setRoom(targetRoom);
        reservation.setCheckIn(request.getCheckIn());
        reservation.setCheckOut(request.getCheckOut());
        reservation.setGuestsCount(request.getGuestsCount());
        reservation.setTotalPrice(newTotalPrice);
        if (reservation.getPaymentStatus() == PaymentStatus.NON_PAGATO) {
            reservation.setDepositAmount(newDepositAmount);
        }

        reservationRepo.save(reservation);
        log.info("Prenotazione {} aggiornata dall'amministratore", reservationId);
        return AdminReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public AdminReservationResponse cancelReservationByAdmin(Long reservationId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() == StayStatus.CANCELLATA) {
            throw new IllegalStateException("La prenotazione è già stata cancellata");
        }
        if (reservation.getStayStatus() == StayStatus.CHECKED_IN || reservation.getStayStatus() == StayStatus.CHECKED_OUT) {
            throw new IllegalStateException("Impossibile annullare una prenotazione già in corso o completata");
        }

        if ((reservation.getPaymentStatus() == PaymentStatus.PAGATO || reservation.getPaymentStatus() == PaymentStatus.SALDATO)
                && reservation.getStripeId() != null) {
            try {
                paymentService.refundPayment(reservation.getStripeId());
                reservation.setPaymentStatus(PaymentStatus.RIMBORSATO);
                log.info("Rimborso Stripe completato da Admin per prenotazione {}", reservationId);
            } catch (Exception e) {
                log.error("Rimborso Stripe fallito per prenotazione {}: {}", reservationId, e.getMessage());
                throw new IllegalStateException("Errore durante il rimborso della caparra su Stripe, riprova più tardi");
            }
        }

        reservation.setStayStatus(StayStatus.CANCELLATA);
        reservationRepo.save(reservation);
        emailService.sendCancellationNotice(reservation);

        return AdminReservationResponse.fromEntity(reservation);
    }

    @Transactional
    public void deleteReservation(Long reservationId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (reservation.getStayStatus() == StayStatus.CONFERMATA || reservation.getStayStatus() == StayStatus.CHECKED_IN) {
            throw new IllegalStateException("Puoi eliminare solo prenotazioni già CANCELLATE o CHECKED_OUT");
        }

        reservationRepo.delete(reservation);
    }
}