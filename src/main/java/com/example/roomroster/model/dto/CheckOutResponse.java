package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.CleaningStatus;
import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.StayStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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

    public static CheckOutResponse fromEntity(Reservation reservation) {
        float remaining = reservation.getPaymentStatus() == PaymentStatus.SALDATO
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