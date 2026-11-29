package com.example.roomroster.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "additional_service")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome del servizio (es. "Ingresso Spa", "Parcheggio Coperto", "Colazione in Camera")
    @Column(nullable = false, length = 100)
    private String name;

    // Costo del servizio
    @Column(nullable = false)
    private Float price;

    @Column(length = 500)
    private String description;

    public AdditionalService(String name, Float price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }
}