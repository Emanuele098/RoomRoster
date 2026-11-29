package com.example.roomroster.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReservationRequest {

    private Long roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestsCount;
    private List<Long> serviceIds = new ArrayList<>();

    public ReservationRequest() {}

    public ReservationRequest(Long roomId, LocalDate checkIn, LocalDate checkOut, Integer guestsCount, List<Long> serviceIds) {
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestsCount = guestsCount;
        this.serviceIds = serviceIds != null ? serviceIds : new ArrayList<>();
    }
}