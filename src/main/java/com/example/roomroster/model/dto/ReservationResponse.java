package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.AdditionalService;
import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.RoomType;
import com.example.roomroster.model.entity.StayStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReservationResponse {

    private Long id;
    private String roomNumber;
    private RoomType roomType;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestsCount;
    private List<String> extraServices;
    private Float totalPrice;
    private Float depositAmount;
    private PaymentStatus paymentStatus;
    private StayStatus stayStatus;

    public ReservationResponse() {}

    public ReservationResponse(Long id, String roomNumber, RoomType roomType,
                               LocalDate checkIn, LocalDate checkOut, Integer guestsCount,
                               List<String> extraServices, Float totalPrice, Float depositAmount,
                               PaymentStatus paymentStatus, StayStatus stayStatus) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestsCount = guestsCount;
        this.extraServices = extraServices;
        this.totalPrice = totalPrice;
        this.depositAmount = depositAmount;
        this.paymentStatus = paymentStatus;
        this.stayStatus = stayStatus;
    }

    public static ReservationResponse fromEntity(Reservation reservation) {
        List<String> serviceNames = new ArrayList<>();
        if (reservation.getExtraServices() != null) {
            for (AdditionalService service : reservation.getExtraServices()) {
                serviceNames.add(service.getName());
            }
        }

        return new ReservationResponse(
                reservation.getId(),
                reservation.getRoom().getRoomNumber(),
                reservation.getRoom().getType(),
                reservation.getCheckIn(),
                reservation.getCheckOut(),
                reservation.getGuestsCount(),
                serviceNames,
                reservation.getTotalPrice(),
                reservation.getDepositAmount(),
                reservation.getPaymentStatus(),
                reservation.getStayStatus()
        );
    }
}