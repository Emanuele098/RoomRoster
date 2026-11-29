package com.example.roomroster.controller;

import com.example.roomroster.model.dto.RoomRequest;
import com.example.roomroster.model.dto.UsersResponse;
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

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<UsersResponse> updateUserRole(
            @PathVariable Long userId,
            @RequestParam Role role,
            @AuthenticationPrincipal Users currentAdmin) {
        return ResponseEntity.ok(adminService.updateUserRole(userId, role, currentAdmin.getId()));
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
}