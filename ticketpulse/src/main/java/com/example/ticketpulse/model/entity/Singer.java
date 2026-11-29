package com.example.ticketpulse.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table( name = "singer" )
@Getter
@Setter
public class Singer {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @Column( nullable = false, length = 40)
    private String name;

    @Column( nullable = false)
    private String description;

    @Column( name = "url_image", length = 500)
    private String urlImage;

    public Singer(){}

    public Singer(Long id, String name, String description){
        this.id = id;
        this.name = name;
        this.description = description;
    }

}
