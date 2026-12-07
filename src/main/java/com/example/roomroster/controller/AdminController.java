package com.example.roomroster.controller;

import com.example.roomroster.model.dto.*;
import com.example.roomroster.model.entity.AdditionalService;
import com.example.roomroster.model.entity.Role;
import com.example.roomroster.model.entity.Room;
import com.example.roomroster.model.entity.Users;
import com.example.roomroster.service.AdminService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<UsersResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PostMapping("/receptionists")
    public ResponseEntity<UsersResponse> createReceptionist(@RequestBody Register request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createReceptionist(request));
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<UsersResponse> updateUser(
            @PathVariable Long userId,
            @RequestBody AdminUserUpdateRequest request,
            @AuthenticationPrincipal Users currentAdmin) {
        return ResponseEntity.ok(adminService.updateUser(userId, request, currentAdmin.getId()));
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<UsersResponse> updateUserRole(
            @PathVariable Long userId,
            @RequestParam Role role,
            @AuthenticationPrincipal Users currentAdmin) {
        return ResponseEntity.ok(adminService.updateUserRole(userId, role, currentAdmin.getId()));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal Users currentAdmin) {
        adminService.deleteUser(userId, currentAdmin.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(adminService.getAllRooms());
    }

    @PostMapping("/rooms")
    public ResponseEntity<Room> createRoom(@RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createRoom(request));
    }

    @DeleteMapping("/rooms/{roomId}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId) {
        adminService.deleteRoom(roomId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/rooms/{roomId}")
    public ResponseEntity<Room> updateRoom(
            @PathVariable Long roomId,
            @RequestBody RoomRequest request) {
        return ResponseEntity.ok(adminService.updateRoom(roomId, request));
    }

    @GetMapping("/services")
    public ResponseEntity<List<AdditionalService>> getAllServices() {
        return ResponseEntity.ok(adminService.getAllServices());
    }

    @PostMapping("/services")
    public ResponseEntity<AdditionalService> createService(@RequestBody AdditionalServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createService(request));
    }

    @PutMapping("/services/{serviceId}")
    public ResponseEntity<AdditionalService> updateService(
            @PathVariable Long serviceId,
            @RequestBody AdditionalServiceRequest request) {
        return ResponseEntity.ok(adminService.updateService(serviceId, request));
    }

    @DeleteMapping("/services/{serviceId}")
    public ResponseEntity<Void> deleteService(@PathVariable Long serviceId) {
        adminService.deleteService(serviceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<AdminReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(adminService.getAllReservations());
    }

    @PutMapping("/reservations/{reservationId}")
    public ResponseEntity<AdminReservationResponse> updateReservation(
            @PathVariable Long reservationId,
            @RequestBody AdminReservationUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateReservationByAdmin(reservationId, request));
    }

    @PutMapping("/reservations/{reservationId}/cancel")
    public ResponseEntity<AdminReservationResponse> cancelReservation(@PathVariable Long reservationId) {
        return ResponseEntity.ok(adminService.cancelReservationByAdmin(reservationId));
    }

    @DeleteMapping("/reservations/{reservationId}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long reservationId) {
        adminService.deleteReservation(reservationId);
        return ResponseEntity.noContent().build();
    }
}