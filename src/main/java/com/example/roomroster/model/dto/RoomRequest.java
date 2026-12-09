package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.RoomType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {
    private String roomNumber;
    private RoomType type;
    private Float priceForNight;
    private Integer maxGuests;
    private String description;
}