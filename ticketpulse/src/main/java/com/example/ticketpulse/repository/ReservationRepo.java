package com.example.ticketpulse.repository;

import com.example.ticketpulse.model.entity.Reservation;
import com.example.ticketpulse.model.entity.ReservationID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, ReservationID> {

    List<Reservation> findByIdIde(Long ide);

    List<Reservation> findByIdIdu(Long idu);
}
