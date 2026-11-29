package com.example.roomroster.model.entity;

public enum PaymentStatus {
    UNPAID,      // Non pagato / in attesa
    PAID,        // Caparra/totale pagato con successo su Stripe
    REFUNDED     // Rimborsato in caso di cancellazione
}