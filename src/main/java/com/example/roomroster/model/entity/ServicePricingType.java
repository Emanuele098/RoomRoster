package com.example.roomroster.model.entity;

public enum ServicePricingType {
    PER_STAY,               // Tariffa fissa per l'intero soggiorno
    PER_NIGHT,              // Moltiplicato per il numero di notti
    PER_PERSON_PER_NIGHT    // Moltiplicato per notti e numero di ospiti
}