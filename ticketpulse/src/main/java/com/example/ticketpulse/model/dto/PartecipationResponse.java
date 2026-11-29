package com.example.ticketpulse.model.dto;


import com.example.ticketpulse.model.entity.Partecipation;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PartecipationResponse {

    private String eventName;
    private String singerName;

    public PartecipationResponse(){}

    public PartecipationResponse(String eventName,String singerName){
        this.eventName=eventName;
        this.singerName=singerName;
    }

    public static PartecipationResponse fromEntity(Partecipation entity){
        return new PartecipationResponse(
                entity.getEvent().getName(),
                entity.getSinger().getName()
        );
    }

}
