package com.example.ticketpulse.model.dto;


import com.example.ticketpulse.model.entity.Promotion;
import com.example.ticketpulse.model.entity.PromotionStatus;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class PromotionResponse {

    private Long id;
    private String organizationName;
    private String motivation;
    private PromotionStatus status;
    private LocalDateTime date;

    public PromotionResponse(){}

    public PromotionResponse(Long id, String organizationName, String motivation, PromotionStatus status, LocalDateTime date){
        this.id = id;
        this.organizationName = organizationName;
        this.motivation = motivation;
        this.status = status;
        this.date = date;
    }

    public static PromotionResponse fromEntity(Promotion promotion){
        return new PromotionResponse(
                promotion.getId(),
                promotion.getOrganizationName(),
                promotion.getMotivation(),
                promotion.getStatus(),
                promotion.getDate()
        );
    }
}
