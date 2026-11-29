package com.example.roomroster.service;

import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.repository.ReservationRepo;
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

    // Inizializza la chiave segreta di Stripe all'avvio dell'applicazione
    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    // Crea la sessione di pagamento per la caparra confirmatoria
    public String createCheckoutSession(Long reservationId, Long userId) throws Exception {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalStateException("Prenotazione non trovata: " + reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Non sei autorizzato a pagare questa prenotazione");
        }

        // Stripe richiede l'importo espresso in centesimi (es. 87.00€ -> 8700 centesimi)
        long amountInCents = BigDecimal.valueOf(reservation.getDepositAmount())
                .multiply(BigDecimal.valueOf(100)).longValue();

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
                                                                .setName("Caparra Soggiorno - Camera " + reservation.getRoom().getRoomNumber())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                // Metadati fondamentali che Stripe ci restituirà nel Webhook
                .putMetadata("reservationId", String.valueOf(reservationId))
                .putMetadata("userId", String.valueOf(userId))
                .build();

        Session session = Session.create(params);
        return session.getUrl();
    }

    // Esegue il rimborso tramite Stripe (in caso di cancellazione valida)
    public String refundPayment(String stripeId) throws Exception {
        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(stripeId)
                .build();

        Refund refund = Refund.create(params);
        return refund.getId();
    }
}