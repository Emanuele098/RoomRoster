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

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Float price;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_type", length = 30)
    private ServicePricingType pricingType = ServicePricingType.PER_NIGHT;

    @Column(length = 500)
    private String description;

    public AdditionalService(String name, Float price, ServicePricingType pricingType, String description) {
        this.name = name;
        this.price = price;
        this.pricingType = pricingType != null ? pricingType : ServicePricingType.PER_NIGHT;
        this.description = description;
    }

    public float calculateCost(long nights, int guests) {
        ServicePricingType mode = this.pricingType != null ? this.pricingType : ServicePricingType.PER_STAY;
        return switch (mode) {
            case PER_NIGHT -> this.price * nights;
            case PER_PERSON_PER_NIGHT -> this.price * nights * guests;
            case PER_STAY -> this.price;
        };
    }
}