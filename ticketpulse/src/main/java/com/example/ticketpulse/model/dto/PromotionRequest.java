package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Promotion;
import com.example.ticketpulse.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PromotionRequest {

    private String organizationName;
    private String motivation;

    public PromotionRequest(){}

    public Promotion toEntity(Users user){
        return new Promotion(user,organizationName,motivation);

    }
}
