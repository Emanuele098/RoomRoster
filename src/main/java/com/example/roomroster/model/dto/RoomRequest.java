package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.RoomType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomRequest {
    private String roomNumber;
    private RoomType type;
    private Float priceForNight;
    private Integer maxGuests;
    private String description;
}