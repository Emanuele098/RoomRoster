package com.example.ticketpulse.controller;

import com.example.ticketpulse.model.dto.Auth;
import com.example.ticketpulse.model.dto.Login;
import com.example.ticketpulse.model.dto.Register;
import com.example.ticketpulse.service.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Auth> register(@RequestBody Register request){
        Auth auth = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(auth);
    }

    @PostMapping("/login")
    public ResponseEntity<Auth> login(@RequestBody Login request){
        Auth auth = authService.login(request);

        return ResponseEntity.ok(auth);
    }
}
