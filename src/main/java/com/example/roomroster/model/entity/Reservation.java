package com.example.roomroster.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Utente che ha effettuato la prenotazione
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    // Camera assegnata o selezionata
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Date del soggiorno
    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    // Numero di ospiti effettivi
    @Column(name = "guests_count", nullable = false)
    private Integer guestsCount;

    // Servizi extra selezionati durante l'upselling (Relazione Molti-a-Molti)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "reservation_services",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "service_id")
    )
    private List<AdditionalService> extraServices = new ArrayList<>();

    // Importo complessivo calcolato
    @Column(name = "total_price", nullable = false)
    private Float totalPrice;

    // Importo della caparra confirmatoria versata
    @Column(name = "deposit_amount", nullable = false)
    private Float depositAmount;

    // Stato del pagamento (UNPAID, PAID, REFUNDED)
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    // Stato operativo del soggiorno (CONFERMATA, CHECKED_IN, CHECKED_OUT, CANCELLATA)
    @Enumerated(EnumType.STRING)
    @Column(name = "stay_status", nullable = false, length = 20)
    private StayStatus stayStatus = StayStatus.CONFERMATA;

    // ID della transazione o sessione Stripe per pagamenti e rimborsi
    @Column(name = "stripe_id")
    private String stripeId;
}