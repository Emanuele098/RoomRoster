package com.example.ticketpulse.controller;

import com.example.ticketpulse.service.ReservationService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class PaymentController {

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
            return ResponseEntity.badRequest().body("Firma non valida");
        }

        System.out.println("EVENTO RICEVUTO DA STRIPE: " + event.getType());

        if ("checkout.session.completed".equals(event.getType())) {
            try {
                // Estrae direttamente l'oggetto dal JSON deserializzato del webhook di Stripe
                Session session = (Session) event.getData().getObject();

                if (session != null && session.getMetadata() != null) {
                    Long ide = Long.valueOf(session.getMetadata().get("ide"));
                    Long idu = Long.valueOf(session.getMetadata().get("idu"));
                    String stripeId = session.getPaymentIntent();

                    System.out.println("METADATI ESTRATTI -> ide: " + ide + ", idu: " + idu + ", stripeId: " + stripeId);

                    reservationService.confirmPayment(ide, idu, stripeId);
                    System.out.println("METODO confirmPayment ESEGUITO CON SUCCESSO!");
                } else {
                    System.err.println("ERRORE: Session o metadati nulli!");
                }
            } catch (Exception e) {
                System.err.println("ERRORE DURANTE LA GESTIONE DEL CHECKOUT: " + e.getMessage());
                e.printStackTrace();
            }
        }

        return ResponseEntity.ok("ok");
    }
}
