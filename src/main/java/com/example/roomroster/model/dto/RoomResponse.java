package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.Room;
import com.example.roomroster.model.entity.RoomType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomResponse {

    private Long id;
    private String number;
    private RoomType type;
    private float priceForNight;
    private Integer maxGuests;
    private String description;

    public RoomResponse() {}

    public RoomResponse(Long id, String roomNumber, RoomType type, float priceForNight, Integer maxGuests, String description) {
        this.id = id;
        this.number = roomNumber;
        this.type = type;
        this.priceForNight = priceForNight;
        this.maxGuests = maxGuests;
        this.description = description;
    }

    public static RoomResponse fromEntity(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getType(),
                room.getPriceForNight(),
                room.getMaxGuests(),
                room.getDescription()
        );
    }
}