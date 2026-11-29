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
        log.info("Ricerca camere disponibili dal {} al {} per {} ospiti", checkIn, checkOut, guests);

        return roomRepo.findAvailableRooms(checkIn, checkOut, guests, type)
                .stream()
                .map(RoomResponse::fromEntity)
                .toList();
    }
}