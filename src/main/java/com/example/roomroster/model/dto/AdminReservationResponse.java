package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.AdditionalService;
import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.RoomType;
import com.example.roomroster.model.entity.StayStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminReservationResponse {
    private Long id;
    private String guestName;
    private String guestEmail;
    private Long roomId;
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

    public static AdminReservationResponse fromEntity(Reservation res) {
        List<String> services = res.getExtraServices() != null
                ? res.getExtraServices().stream().map(AdditionalService::getName).toList()
                : List.of();

        return new AdminReservationResponse(
                res.getId(),
                res.getUser().getName() + " " + res.getUser().getSurname(),
                res.getUser().getEmail(),
                res.getRoom().getId(),
                res.getRoom().getRoomNumber(),
                res.getRoom().getType(),
                res.getCheckIn(),
                res.getCheckOut(),
                res.getGuestsCount(),
                services,
                res.getTotalPrice(),
                res.getDepositAmount(),
                res.getPaymentStatus(),
                res.getStayStatus()
        );
    }
}