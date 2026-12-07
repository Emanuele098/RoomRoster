package com.example.roomroster.service;

import com.example.roomroster.model.dto.RoomResponse;
import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.Room;
import com.example.roomroster.model.entity.RoomType;
import com.example.roomroster.repository.RoomRepo;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomServiceTest {

    private RoomRepo stubRoomRepo(List<Room> roomsToReturn, AtomicBoolean called) {
        return (RoomRepo) Proxy.newProxyInstance(
                RoomRepo.class.getClassLoader(),
                new Class<?>[]{RoomRepo.class},
                (proxy, method, args) -> {
                    called.set(true);
                    if ("findAvailableRooms".equals(method.getName())) {
                        return roomsToReturn;
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    @Test
    void findAvailableRoomsRejectsPastCheckIn() {
        AtomicBoolean called = new AtomicBoolean(false);
        RoomService roomService = new RoomService(stubRoomRepo(List.of(), called));
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> roomService.findAvailableRooms(yesterday, tomorrow, 1, null));

        assertEquals("La data di check-in non può essere nel passato", ex.getMessage());
        assertFalse(called.get());
    }

    @Test
    void findAvailableRoomsRejectsZeroOrNegativeGuests() {
        AtomicBoolean called = new AtomicBoolean(false);
        RoomService roomService = new RoomService(stubRoomRepo(List.of(), called));
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> roomService.findAvailableRooms(today, tomorrow, 0, null));

        assertEquals("Il numero di ospiti deve essere almeno 1", ex.getMessage());
        assertFalse(called.get());
    }

    @Test
    void findAvailableRoomsRejectsCheckOutBeforeOrEqualCheckIn() {
        AtomicBoolean called = new AtomicBoolean(false);
        RoomService roomService = new RoomService(stubRoomRepo(List.of(), called));
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> roomService.findAvailableRooms(tomorrow, tomorrow, 2, null));

        assertEquals("La data di check-in deve precedere la data di check-out", ex.getMessage());
        assertFalse(called.get());
    }

    @Test
    void findAvailableRoomsReturnsRoomsForValidParameters() {
        AtomicBoolean called = new AtomicBoolean(false);
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        Room room = new Room("101", RoomType.SINGOLA, 80f, 2, CleaningStatus.PULITA, "Camera test");
        room.setId(1L);
        RoomService roomService = new RoomService(stubRoomRepo(List.of(room), called));

        List<RoomResponse> result = roomService.findAvailableRooms(today, tomorrow, 1, null);

        assertTrue(called.get());
        assertEquals(1, result.size());
        assertEquals("101", result.get(0).getNumber());
    }
}
