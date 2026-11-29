package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.PaymentStatus;
import com.example.ticketpulse.model.entity.Reservation;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ReservationResponse {

    private String eventName;
    private String placeName;
    private String city;
    private LocalDate date;
    private LocalTime time;
    private int tickets;
    private float totalPrice;
    private PaymentStatus status;

    public ReservationResponse(){}

    public ReservationResponse(String eventName, String placeName, String city,
                               LocalDate date, LocalTime time, int tickets,
                               float totalPrice, PaymentStatus status ){
        this.eventName = eventName;
        this.placeName = placeName;
        this.city = city;
        this.date = date;
        this.time = time;
        this.tickets = tickets;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public static ReservationResponse fromEntity(Reservation entity){
        int tickets = entity.getTickets();
        float priceEvent = entity.getEvent().getPrice();
        return new ReservationResponse(
                entity.getEvent().getName(),
                entity.getEvent().getPlace().getName(),
                entity.getEvent().getPlace().getCity(),
                entity.getEvent().getDate(),
                entity.getEvent().getTime(),
                tickets,
                priceEvent*tickets,
                entity.getStatus()
        );
    }

}
