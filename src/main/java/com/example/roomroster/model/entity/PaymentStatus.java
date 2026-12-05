package com.example.roomroster.model.entity;

public enum PaymentStatus {
    NON_PAGATO,  // Non pagato / in attesa
    PAGATO,      // Caparra pagata su Stripe (rimane saldo da versare in hotel)
    SALDATO,     // Saldo completo incassato (caparra + saldo in hotel)
    RIMBORSATO   // Rimborsato in caso di cancellazione
}