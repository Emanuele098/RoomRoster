package com.example.roomroster.controller;

import com.example.roomroster.service.ReservationService;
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
                // Estrae l'oggetto Session dall'evento del webhook
                Session session = (Session) event.getDataObjectDeserializer().deserializeUnsafe();

                if (session != null && session.getMetadata() != null) {
                    Long reservationId = Long.valueOf(session.getMetadata().get("reservationId"));
                    String stripeId = session.getPaymentIntent();

                    reservationService.confirmPayment(reservationId, stripeId);
                    System.out.println("PAGAMENTO CONFERMATO per la prenotazione " + reservationId);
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