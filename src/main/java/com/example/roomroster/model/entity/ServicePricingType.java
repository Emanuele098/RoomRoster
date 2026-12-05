package com.example.roomroster.model.entity;

public enum ServicePricingType {
    PER_SOGGIORNO,            // Tariffa fissa per l'intero soggiorno
    PER_NOTTE,                // Moltiplicato per il numero di notti
    PER_PERSONA_PER_NOTTE     // Moltiplicato per notti e numero di ospiti
}