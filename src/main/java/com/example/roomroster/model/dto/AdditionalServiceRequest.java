package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.ServicePricingType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalServiceRequest {
    private String name;
    private Float price;
    private ServicePricingType pricingType;
    private String description;
}