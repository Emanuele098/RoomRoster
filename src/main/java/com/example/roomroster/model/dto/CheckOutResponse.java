package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.StayStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckOutResponse {

    private Long reservationId;
    private String roomNumber;
    private String guestName;
    private Float totalPrice;
    private Float depositPaid;
    private Float remainingBalance;
    private PaymentStatus paymentStatus;
    private StayStatus stayStatus;
    private CleaningStatus roomCleaningStatus;

    public CheckOutResponse() {}

    public CheckOutResponse(Long reservationId, String roomNumber, String guestName,
                            Float totalPrice, Float depositPaid, Float remainingBalance,
                            PaymentStatus paymentStatus, StayStatus stayStatus, CleaningStatus roomCleaningStatus) {
        this.reservationId = reservationId;
        this.roomNumber = roomNumber;
        this.guestName = guestName;
        this.totalPrice = totalPrice;
        this.depositPaid = depositPaid;
        this.remainingBalance = remainingBalance;
        this.paymentStatus = paymentStatus;
        this.stayStatus = stayStatus;
        this.roomCleaningStatus = roomCleaningStatus;
    }

    public static CheckOutResponse fromEntity(Reservation reservation) {
        float remaining = reservation.getPaymentStatus() == PaymentStatus.FULLY_PAID
                ? 0.0f
                : Math.round((reservation.getTotalPrice() - reservation.getDepositAmount()) * 100.0f) / 100.0f;
        String guest = reservation.getUser().getName() + " " + reservation.getUser().getSurname();

        return new CheckOutResponse(
                reservation.getId(),
                reservation.getRoom().getRoomNumber(),
                guest,
                reservation.getTotalPrice(),
                reservation.getDepositAmount(),
                remaining,
                reservation.getPaymentStatus(),
                reservation.getStayStatus(),
                reservation.getRoom().getCleaningStatus()
        );
    }
}