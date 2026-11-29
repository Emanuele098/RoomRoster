package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Event;
import com.example.ticketpulse.model.entity.Place;
import com.example.ticketpulse.model.entity.Users;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class EventRequest {

    private String name;
    private Long idp; //id del luogo dove avviene l'evento
    private Float price;
    private LocalDate date;
    private LocalTime time;
    private String urlImage;

    public EventRequest(){}

    public Event toEntity(Place place, Users manager){
        Event entity = new Event();
        entity.setName(this.name);
        entity.setPlace(place);
        entity.setManager(manager);
        entity.setPrice(this.price);
        entity.setAvailableSeats(place.getSeating());
        entity.setDate(this.date);
        entity.setTime(this.time);
        entity.setUrlImage(this.urlImage);
        return entity;
    }

}
