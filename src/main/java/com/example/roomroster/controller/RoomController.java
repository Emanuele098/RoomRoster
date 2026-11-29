package com.example.roomroster.controller;

import com.example.roomroster.model.dto.RoomResponse;
import com.example.roomroster.model.entity.RoomType;
import com.example.roomroster.service.RoomService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@AllArgsConstructor
public class RoomController {

    private RoomService roomService;

    @GetMapping("/available")
    public ResponseEntity<List<RoomResponse>> findAvailableRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam Integer guests,
            @RequestParam(required = false) RoomType type) {

        return ResponseEntity.ok(roomService.findAvailableRooms(checkIn, checkOut, guests, type));
    }
}