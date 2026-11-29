package com.example.ticketpulse.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table ( name = "partecipation")
@Getter
@Setter
public class Partecipation {

    @EmbeddedId
    private PartecipationID id;

    @ManyToOne ( fetch = FetchType.LAZY )
    @MapsId("ide")
    @JoinColumn(name = "ide")
    private Event event;

    @ManyToOne ( fetch = FetchType.LAZY )
    @MapsId("ids")
    @JoinColumn( name = "ids")
    private Singer singer;

    public Partecipation(){}

    public Partecipation(PartecipationID id){
        this.id = id;
    }

    public Partecipation(Event e, Singer s){
        this.event = e;
        this.singer = s;
        this.id = new PartecipationID(e.getId(),s.getId());
    }
}
