package com.example.ticketpulse.controller;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.entity.Place;
import com.example.ticketpulse.repository.PlaceRepo;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/places")
@AllArgsConstructor
public class PlaceController {

    private PlaceRepo placeRepo;

    @GetMapping
    public ResponseEntity<List<Place>> findAll(){
        return ResponseEntity.ok(placeRepo.findAll());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<Place>> findByName(@PathVariable String name){
        return ResponseEntity.ok(placeRepo.findByNameContainingIgnoreCase(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Place> findById(@PathVariable Long id){
        Place place = placeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Luogo non trovato: "+id));

        return ResponseEntity.ok(place);
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<List<Place>> findByCity(@PathVariable String city){
        return ResponseEntity.ok(placeRepo.findByCity(city));
    }
}
