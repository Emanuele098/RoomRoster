package com.example.roomroster.controller;

import com.example.roomroster.service.ReservationService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Firma webhook Stripe non valida: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Firma non valida");
        }

        log.info("Ricevuto evento Stripe: {}", event.getType());

        if ("checkout.session.completed".equals(event.getType())) {
            try {
                StripeObject stripeObject = event.getDataObjectDeserializer()
                        .getObject()
                        .orElseGet(() -> {
                            try {
                                return event.getDataObjectDeserializer().deserializeUnsafe();
                            } catch (Exception ex) {
                                throw new RuntimeException("Impossibile deserializzare l'oggetto evento Stripe", ex);
                            }
                        });

                if (!(stripeObject instanceof Session session)) {
                    log.error("Oggetto evento non è una Session Stripe: {}", stripeObject);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Oggetto sessione non valido");
                }

                if (session.getMetadata() != null && session.getMetadata().get("reservationId") != null) {
                    Long reservationId = Long.valueOf(session.getMetadata().get("reservationId"));
                    String stripeId = session.getPaymentIntent();

                    log.info("Conferma pagamento per prenotazione ID: {}, Stripe PaymentIntent: {}", reservationId, stripeId);
                    reservationService.confirmPayment(reservationId, stripeId);
                } else {
                    log.error("Sessione o metadati reservationId nulli nell'evento Stripe");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Dati sessione mancanti");
                }
            } catch (Exception e) {
                log.error("Errore durante l'elaborazione del checkout Stripe: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Errore interno elaborazione webhook");
            }
        }

        return ResponseEntity.ok("ok");
    }


}