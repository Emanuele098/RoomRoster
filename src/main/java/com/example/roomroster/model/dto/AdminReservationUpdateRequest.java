package com.example.roomroster.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AdminReservationUpdateRequest {
    private Long roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestsCount;
}