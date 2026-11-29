package com.example.roomroster.repository;

import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.StayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, Long> {

    // Storico prenotazioni di un cliente
    List<Reservation> findByUserId(Long userId);

    // Trova prenotazioni per camera
    List<Reservation> findByRoomId(Long roomId);

    // Utile per la Dashboard Reception: arrivi del giorno
    @Query("SELECT r FROM Reservation r WHERE r.checkIn = :checkIn AND r.stayStatus = :status")
    List<Reservation> findTodayArrivals(@Param("checkIn") LocalDate checkIn, @Param("status") StayStatus status);

    // Utile per la Dashboard Reception: partenze del giorno
    @Query("SELECT r FROM Reservation r WHERE r.checkOut = :checkOut AND r.stayStatus = :status")
    List<Reservation> findTodayDepartures(@Param("checkOut") LocalDate checkOut, @Param("status") StayStatus status);

    // Ricerca per ID sessione Stripe (usato dal Webhook di pagamento)
    Optional<Reservation> findByStripeId(String stripeId);
}