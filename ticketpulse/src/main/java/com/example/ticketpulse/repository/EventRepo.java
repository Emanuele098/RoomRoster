package com.example.ticketpulse.repository;

import com.example.ticketpulse.model.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepo extends JpaRepository<Event,Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(Long id);

    List<Event> findByNameContainingIgnoreCase(String name);

    List<Event> findByManagerId(Long usersId);


    List<Event> findByPlaceId(Long placeId);

    @Override
    List<Event> findAll();

    @Query("""
    select distinct p.event from Partecipation p
    where lower(p.singer.name) like lower(concat('%', :name, '%'))
    """)
    List<Event> findBySingerName(String name);
}
