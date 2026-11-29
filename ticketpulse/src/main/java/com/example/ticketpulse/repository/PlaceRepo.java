package com.example.ticketpulse.repository;

import com.example.ticketpulse.model.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceRepo extends JpaRepository<Place,Long> {

    Optional<Place> findById(Long id);

    List<Place> findByNameContainingIgnoreCase(String name);

    @Override
    List<Place> findAll();

    List<Place> findByCity(String city);
}
