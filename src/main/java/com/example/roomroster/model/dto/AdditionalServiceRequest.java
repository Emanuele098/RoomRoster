package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.ServicePricingType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdditionalServiceRequest {
    private String name;
    private Float price;
    private ServicePricingType pricingType;
    private String description;
}