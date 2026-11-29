package com.example.ticketpulse.repository;


import com.example.ticketpulse.model.entity.Singer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SingerRepo extends JpaRepository<Singer,Long> {

    Optional<Singer> findById(Long id);

    List<Singer> findByNameContainingIgnoreCase(String name);

    @Override
    List<Singer> findAll();
}
