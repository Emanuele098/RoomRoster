package com.example.ticketpulse.controller;

import com.example.ticketpulse.model.dto.EventRequest;
import com.example.ticketpulse.model.dto.EventResponse;
import com.example.ticketpulse.model.dto.EventUpdate;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.service.EventService;
import com.example.ticketpulse.service.SeatAvailabilityNotifier;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@AllArgsConstructor
public class EventController {

    private EventService eventService;

    private final SeatAvailabilityNotifier notifier;

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@RequestBody EventRequest request, @AuthenticationPrincipal Users user){
        EventResponse eventResponse = eventService.createEvent(request,user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(eventResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(eventService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> findAll(){
        return ResponseEntity.ok(eventService.findAll());
    }

    @GetMapping("/search-by-name/{name}")
    public ResponseEntity<List<EventResponse>> findByName(@PathVariable String name){
        return ResponseEntity.ok(eventService.findByName(name));
    }

    @GetMapping("/search-by-place/{idp}")
    public ResponseEntity<List<EventResponse>> findByPlace(@PathVariable Long idp){
        return ResponseEntity.ok(eventService.findByPlace(idp));
    }

    @GetMapping("/my-events")
    public ResponseEntity<List<EventResponse>> findByManager(@AuthenticationPrincipal Users user){
        return ResponseEntity.ok(eventService.findByManager(user.getId()));
    }

    @GetMapping("/search-by-singer/{name}")
    public ResponseEntity<List<EventResponse>> findBySingerName(@PathVariable String name){
        return ResponseEntity.ok(eventService.findBySingerName(name));
    }

    @GetMapping(value = "/subscribe/{ide}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeToEvent(@PathVariable Long ide) {
        return notifier.subscribe(ide);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @RequestBody EventUpdate request,
            @AuthenticationPrincipal Users manager) {
        return ResponseEntity.ok(eventService.updateEvent(id, request, manager.getId()));
    }

    @PostMapping("/{id}/question")
    public ResponseEntity<String> questionByUser(@PathVariable Long id, @RequestBody String question,@AuthenticationPrincipal Users user){
        eventService.questionByUser(user.getId(), id,question);
        return ResponseEntity.status(HttpStatus.CREATED).body("L'email è stata inviata con successo");
    }

}
