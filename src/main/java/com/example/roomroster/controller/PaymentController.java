package com.example.roomroster.controller;

import com.example.roomroster.service.ReservationService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final ReservationService reservationService;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {

        Event event;
        try {
            // Verifica crittografica che la richiesta provenga realmente da Stripe
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Firma webhook Stripe non valida: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Firma non valida");
        }

        log.info("Ricevuto evento Stripe: {}", event.getType());

        // Gestione dell'evento di completamento pagamento
        if ("checkout.session.completed".equals(event.getType())) {
            try {
                Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);

                if (session != null && session.getMetadata() != null) {
                    Long reservationId = Long.valueOf(session.getMetadata().get("reservationId"));
                    String stripeId = session.getPaymentIntent();

                    log.info("Conferma pagamento per prenotazione ID: {}, Stripe PaymentIntent: {}", reservationId, stripeId);
                    reservationService.confirmPayment(reservationId, stripeId);
                } else {
                    log.error("Sessione o metadati nulli nell'evento Stripe");
                }
            } catch (Exception e) {
                log.error("Errore durante l'elaborazione del checkout Stripe: {}", e.getMessage(), e);
            }
        }

        // Risponde 200 OK a Stripe per confermare che l'evento è stato ricevuto
        return ResponseEntity.ok("ok");
    }
}