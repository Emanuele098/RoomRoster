package com.example.roomroster.service;

import com.example.roomroster.model.dto.RoomResponse;
import com.example.roomroster.model.entity.RoomType;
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
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    private RoomRepo roomRepo;

    @Transactional(readOnly = true)
    public List<RoomResponse> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, Integer guests, RoomType type) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Le date di check-in e check-out sono obbligatorie");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La data di check-in non può essere nel passato");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("La data di check-in deve precedere la data di check-out");
        }
        if (guests == null || guests <= 0) {
            throw new IllegalArgumentException("Il numero di ospiti deve essere almeno 1");
        }

        log.info("Ricerca camere disponibili dal {} al {} per {} ospiti", checkIn, checkOut, guests);

        return roomRepo.findAvailableRooms(checkIn, checkOut, guests, type)
                .stream()
                .map(RoomResponse::fromEntity)
                .toList();
    }
}