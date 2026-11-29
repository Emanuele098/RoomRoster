package com.example.ticketpulse.model.entity;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class PartecipationID implements Serializable {

    private Long ide; //id dell'evento
    private Long ids; //id del cantante/i che partecipa/ano all'evento

    public PartecipationID(){}

    public PartecipationID(Long ide, Long ids){
        this.ide = ide;
        this.ids = ids;
    }
}
