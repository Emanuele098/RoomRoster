package com.example.roomroster.service;

import com.example.roomroster.exception.ResourceNotFoundException;
import com.example.roomroster.model.entity.PaymentStatus;
import com.example.roomroster.model.entity.Reservation;
import com.example.roomroster.model.entity.StayStatus;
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
import java.util.Map;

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

    public String createCheckoutSession(Long reservationId, Long userId) throws Exception {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Prenotazione non trovata: " + reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Non sei autorizzato a pagare questa prenotazione");
        }

        if (reservation.getPaymentStatus() == PaymentStatus.PAGATO || reservation.getPaymentStatus() == PaymentStatus.SALDATO) {
            throw new IllegalStateException("La caparra per questa prenotazione è già stata pagata");
        }

        if (reservation.getStayStatus() == StayStatus.CANCELLATA) {
            throw new IllegalStateException("Impossibile pagare una prenotazione cancellata");
        }

        long amountInCents = BigDecimal.valueOf(reservation.getDepositAmount())
                .multiply(BigDecimal.valueOf(100)).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/pagamento-riuscito?session_id={CHECKOUT_SESSION_ID}")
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
                .putMetadata("reservationId", String.valueOf(reservationId))
                .putMetadata("userId", String.valueOf(userId))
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

    public Map<String, Object> verifyAndExtractPaidSession(String sessionId, Long currentUserId) throws Exception {
        Session session = Session.retrieve(sessionId);

        if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
            throw new IllegalStateException("Il pagamento per questa sessione non risulta completato");
        }

        if (session.getMetadata() == null || session.getMetadata().get("reservationId") == null) {
            throw new IllegalStateException("Metadati prenotazione mancanti nella sessione Stripe");
        }

        String metaUserId = session.getMetadata().get("userId");
        if (metaUserId != null && !Long.valueOf(metaUserId).equals(currentUserId)) {
            throw new IllegalStateException("Sessione non appartenente all'utente autenticato");
        }

        Long reservationId = Long.valueOf(session.getMetadata().get("reservationId"));
        String stripeId = session.getPaymentIntent();

        return Map.of(
                "reservationId", reservationId,
                "stripeId", stripeId != null ? stripeId : session.getId()
        );
    }
}