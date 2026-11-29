package com.example.ticketpulse.model.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class EventUpdate {
    private Float price;
    private LocalDate date;
    private LocalTime time;
    private String urlImage;

    public EventUpdate(){}
}
