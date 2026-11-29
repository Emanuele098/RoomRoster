package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Event;
import com.example.ticketpulse.model.entity.Partecipation;
import com.example.ticketpulse.model.entity.Singer;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartecipationRequest {

    private Long ide; //l'id dell'evento
    private Long ids; //l'id del cantante

    public PartecipationRequest(){}

    public Partecipation toEntity(Event event, Singer singer){
        return new Partecipation(event,singer);
    }

}
