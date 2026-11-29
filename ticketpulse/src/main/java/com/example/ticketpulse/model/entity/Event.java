package com.example.ticketpulse.model.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table ( name = "event")
@Getter
@Setter
public class Event {

    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne ( fetch = FetchType.LAZY)
    @JoinColumn ( name = "idp", nullable = false )
    private Place place;

    @ManyToOne ( fetch = FetchType.LAZY)
    @JoinColumn ( name = "idm", nullable = false )
    private Users manager;

    @Column ( nullable = false, length = 60)
    private String name;

    @Column ( nullable = false )
    private Integer availableSeats;

    @Column ( nullable = false )
    private Float price;

    @Column ( nullable = false )
    private LocalDate date;

    @Column ( nullable = false )
    private LocalTime time;

    @Column( name = "url_image", length = 500)
    private String urlImage;

    public Event(){}

    public Event(Long id, Place place, Users manager, String name, Integer availableSeats, Float price, LocalDate date, LocalTime time){
        this.id = id;
        this.manager = manager;
        this.place = place;
        this.name = name;
        this.availableSeats = availableSeats;
        this.price = price;
        this.date = date;
        this.time = time;
    }

}
