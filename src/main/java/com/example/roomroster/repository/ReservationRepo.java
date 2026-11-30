package com.example.roomroster.repository;

import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.StayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByRoomId(Long roomId);

    List<Reservation> findByStayStatus(StayStatus stayStatus);

    @Query("SELECT r FROM Reservation r WHERE r.checkIn = :checkIn AND r.stayStatus = :status")
    List<Reservation> findTodayArrivals(@Param("checkIn") LocalDate checkIn, @Param("status") StayStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.checkOut = :checkOut AND r.stayStatus = :status")
    List<Reservation> findTodayDepartures(@Param("checkOut") LocalDate checkOut, @Param("status") StayStatus status);

    Optional<Reservation> findByStripeId(String stripeId);

    List<Reservation> findByPaymentStatusAndStayStatusAndCreatedAtBefore(
            PaymentStatus paymentStatus,
            StayStatus stayStatus,
            LocalDateTime threshold
    );

    @Query("SELECT COUNT(r) > 0 FROM Reservation r JOIN r.extraServices s WHERE s.id = :serviceId")
    boolean existsByExtraServiceId(@Param("serviceId") Long serviceId);
}