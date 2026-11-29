package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Event;
import com.example.ticketpulse.model.entity.PaymentStatus;
import com.example.ticketpulse.model.entity.Reservation;
import com.example.ticketpulse.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationRequest {

    private Long ide; //l'id dell'evento
    private int tickets;

    public ReservationRequest(){}

    public Reservation toEntity(Event e, Users u){
        return new Reservation(e,u,this.tickets,PaymentStatus.unpaid);
    }



}
