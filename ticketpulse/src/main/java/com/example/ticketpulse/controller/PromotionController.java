package com.example.ticketpulse.controller;

import com.example.ticketpulse.model.dto.PromotionRequest;
import com.example.ticketpulse.model.dto.PromotionResponse;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.service.PromotionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotion")
@AllArgsConstructor
public class PromotionController {

    private PromotionService promotionService;

    @PostMapping
    public ResponseEntity<PromotionResponse> createRequest(@RequestBody PromotionRequest request, @AuthenticationPrincipal Users user){
        PromotionResponse promotionResponse = promotionService.createRequest(request, user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(promotionResponse);
    }

    @GetMapping("/approve")
    public ResponseEntity<String> approve(@RequestParam String token){
        String messaggio = promotionService.approve(token);
        String html = "<html><body><h2>" + messaggio + "</h2></body></html>";
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }

    @GetMapping("/reject")
    public ResponseEntity<String> reject(@RequestParam String token){
        String messaggio = promotionService.reject(token);
        String html = "<html><body><h2>"+ messaggio +"</h2></body></html>";
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html);
    }
}
