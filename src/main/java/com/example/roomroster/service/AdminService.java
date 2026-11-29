package com.example.roomroster.service;

import com.example.roomroster.exception.ResourceNotFoundException;
import com.example.roomroster.model.dto.RoomRequest;
import com.example.roomroster.model.dto.UsersResponse;
import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.Role;
import com.example.roomroster.model.entity.Room;
import com.example.roomroster.model.entity.Users;
import com.example.roomroster.repository.ReservationRepo;
import com.example.roomroster.repository.RoomRepo;
import com.example.roomroster.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class AdminService {

    private final UsersRepo usersRepo;
    private final RoomRepo roomRepo;
    private final ReservationRepo reservationRepo;

    @Transactional(readOnly = true)
    public List<UsersResponse> getAllUsers() {
        return usersRepo.findAll().stream()
                .map(UsersResponse::fromEntity)
                .toList();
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
}