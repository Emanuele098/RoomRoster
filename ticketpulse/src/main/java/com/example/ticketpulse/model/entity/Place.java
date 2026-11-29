package com.example.ticketpulse.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table( name = "place")
@Getter
@Setter
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( nullable = false, length = 60)
    private String name;

    @Column ( nullable = false)
    private String description;

    @Column ( nullable = false, length = 30)
    private String city;

    @Column ( nullable = false)
    private Integer seating;

    @Column( name = "url_image", length = 500)
    private String urlImage;

    /*@OneToMany ( mappedBy = "place",
                 fetch = FetchType.LAZY
                )
    private List<Event> events = new ArrayList<>();*/

    public Place(){};

    public Place(Long id, String name, String description, String city, Integer seating){
        this.id = id;
        this.name = name;
        this.description = description;
        this.city = city;
        this.seating = seating;
    }
}
