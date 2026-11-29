package com.example.ticketpulse.controller;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.entity.Singer;
import com.example.ticketpulse.repository.SingerRepo;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/singers")
@AllArgsConstructor
public class SingerController {

    private SingerRepo singerRepo;

    @GetMapping
    public ResponseEntity<List<Singer>> findAll(){
        return ResponseEntity.ok(singerRepo.findAll());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<Singer>> findByName(@PathVariable String name){
        return ResponseEntity.ok(singerRepo.findByNameContainingIgnoreCase(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Singer> findById(@PathVariable Long id){
        Singer singer = singerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cantante non trovato: "+id));
        return ResponseEntity.ok(singer);
    }
}
