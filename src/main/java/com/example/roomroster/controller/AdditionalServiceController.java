package com.example.roomroster.controller;

import com.example.roomroster.model.entity.AdditionalService;
import com.example.roomroster.repository.AdditionalServiceRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@AllArgsConstructor
public class AdditionalServiceController {

    private final AdditionalServiceRepo additionalServiceRepo;

    @GetMapping
    public ResponseEntity<List<AdditionalService>> getAllAvailableServices() {
        return ResponseEntity.ok(additionalServiceRepo.findAll(Sort.by(Sort.Direction.ASC, "id")));
    }
}