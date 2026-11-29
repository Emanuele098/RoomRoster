package com.example.ticketpulse.controller;

import com.example.ticketpulse.model.dto.PartecipationRequest;
import com.example.ticketpulse.model.dto.PartecipationResponse;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.service.PartecipationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partecipations")
@AllArgsConstructor
public class PartecipationController {

    private PartecipationService partecipationService;

    @PostMapping
    public ResponseEntity<PartecipationResponse> createPartecipation(@RequestBody PartecipationRequest request,@AuthenticationPrincipal Users user){
        PartecipationResponse partecipationResponse = partecipationService.createPartecipation(request,user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(partecipationResponse);
    }

    @GetMapping("/event/{ide}")
    public ResponseEntity<List<PartecipationResponse>> findByEvent(@PathVariable Long ide){
        return ResponseEntity.ok(partecipationService.findByEvent(ide));
    }

    @GetMapping("/singer/{ids}")
    public ResponseEntity<List<PartecipationResponse>> findBySinger(@PathVariable Long ids){
        return ResponseEntity.ok(partecipationService.findBySinger(ids));
    }

    @DeleteMapping("/delete/{ide}/{ids}")
    public ResponseEntity<Void> deletePartecipation(@PathVariable Long ide,@PathVariable Long ids, @AuthenticationPrincipal Users user){
        partecipationService.deletePartecipation(ide,ids,user.getId());

        return ResponseEntity.noContent().build();
    }
}
