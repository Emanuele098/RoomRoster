package com.example.ticketpulse.service;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.entity.Reservation;
import com.example.ticketpulse.model.entity.ReservationID;
import com.example.ticketpulse.repository.ReservationRepo;
import com.stripe.Stripe;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final ReservationRepo reservationRepo;

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public PaymentService(ReservationRepo reservationRepo) {
        this.reservationRepo = reservationRepo;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    public String createCheckoutSession(Long ide, Long idu) throws Exception {

        Reservation reservation = reservationRepo.findById(new ReservationID(ide, idu))
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata"));

        long amountInCents = BigDecimal.valueOf(
                reservation.getEvent().getPrice() * reservation.getTickets()
        ).multiply(BigDecimal.valueOf(100)).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/pagamento-riuscito")
                .setCancelUrl(frontendUrl + "/pagamento-annullato")
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("eur")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(reservation.getEvent().getName())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .putMetadata("ide", String.valueOf(ide))
                .putMetadata("idu", String.valueOf(idu))
                .build();

        Session session = Session.create(params);
        return session.getUrl();
    }

    public String refundPayment(String stripeId) throws Exception {
        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(stripeId)
                .build();

        Refund refund = Refund.create(params);
        return refund.getId();
    }
}
