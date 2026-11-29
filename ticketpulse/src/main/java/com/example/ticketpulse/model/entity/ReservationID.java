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
public class ReservationID implements Serializable{

    private Long ide; //id dell'evento
    private Long idu; //id dell'utente che sta prenotando l'evento

    public ReservationID(){}

    public ReservationID(Long ide, Long idu){
        this.ide = ide;
        this.idu = idu;
    }
}
