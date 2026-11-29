package com.example.ticketpulse.repository;

import com.example.ticketpulse.model.entity.Partecipation;
import com.example.ticketpulse.model.entity.PartecipationID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PartecipationRepo extends JpaRepository<Partecipation, PartecipationID> {

    List<Partecipation> findByIdIde(Long ide);

    List<Partecipation> findByIdIds(Long ids);

    @Query("""
    select p from Partecipation p
    where p.singer.id = :singerId
    and p.event.date = :date
    """)
    List<Partecipation> findBySingerAndDate(Long singerId, LocalDate date);
}
