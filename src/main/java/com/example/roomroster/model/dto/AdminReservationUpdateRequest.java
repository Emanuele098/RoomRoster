package com.example.roomroster.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminReservationUpdateRequest {
    private Long roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestsCount;
}