package com.example.roomroster.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numero fisico della camera (es. "101", "204"), deve essere univoco
    @Column(name = "room_number", nullable = false, unique = true, length = 10)
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomType type;

    // Prezzo a notte
    @Column(name = "price_for_night", nullable = false)
    private Float priceForNight;

    // Numero massimo di ospiti ammessi
    @Column(name = "max_guests", nullable = false)
    private Integer maxGuests;

    // Stato di pulizia per la dashboard reception
    @Enumerated(EnumType.STRING)
    @Column(name = "cleaning_status", nullable = false, length = 20)
    private CleaningStatus cleaningStatus = CleaningStatus.PULITA;

    @Column(length = 500)
    private String description;

    // Costruttore di comodo
    public Room(String roomNumber, RoomType type, Float priceForNight, Integer maxGuests, CleaningStatus cleaningStatus, String description) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.priceForNight = priceForNight;
        this.maxGuests = maxGuests;
        this.cleaningStatus = cleaningStatus;
        this.description = description;
    }
}