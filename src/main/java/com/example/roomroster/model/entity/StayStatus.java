package com.example.roomroster.model.entity;

public enum StayStatus {
    CONFERMATA,   // Prenotazione valida e confermata
    CHECKED_IN,   // Ospite arrivato in hotel (check-in effettuato dalla reception)
    CHECKED_OUT,  // Ospite partito (check-out effettuato)
    CANCELLATA    // Prenotazione annullata dal cliente
}