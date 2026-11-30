package com.example.roomroster.model.entity;

public enum PaymentStatus {
    UNPAID,      // Non pagato / in attesa
    PAID,        // Caparra pagata su Stripe (rimane saldo da versare in hotel)
    FULLY_PAID,  // Saldo completo incassato (caparra + saldo in hotel)
    REFUNDED     // Rimborsato in caso di cancellazione
}