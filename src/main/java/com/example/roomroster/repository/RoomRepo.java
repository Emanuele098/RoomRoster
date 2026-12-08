package com.example.roomroster.repository;

import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.Room;
import com.example.roomroster.model.entity.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepo extends JpaRepository<Room, Long> {

    boolean existsByRoomNumber(String roomNumber);

    List<Room> findByType(RoomType type);
    List<Room> findByCleaningStatus(CleaningStatus cleaningStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT r FROM Room r
        WHERE r.maxGuests >= :guests
        AND (:type IS NULL OR r.type = :type)
        AND r.id NOT IN (
                     SELECT res.room.id FROM Reservation res
                     WHERE res.stayStatus NOT IN ('CANCELLATA', 'CHECKED_OUT')
                     AND res.checkIn < :checkOut
                     AND res.checkOut > :checkIn
                 )
    """)
    List<Room> findAvailableRooms(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            @Param("type") RoomType type
    );
}