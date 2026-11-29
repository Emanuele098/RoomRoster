package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Event;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class EventResponse {

    private Long id;
    private String name;
    private String city;
    private String placeName;
    private String placeUrlImage;
    private String placeDescription;
    private String managerName;
    private String managerSurname;
    private Integer availableSeats;
    private Float price;
    private LocalDate date;
    private LocalTime time;
    private String urlImage;
    private List<SingerInfo> singers;

    public EventResponse(){}

    public EventResponse(Long id,String name, String city, String placeName,String placeDescription , String managerName, String managerSurname, Integer availableSeats,
                         Float price, LocalDate date, LocalTime time,List<SingerInfo> singers,String urlImage,String placeUrlImage){
        this.id = id;
        this.name = name;
        this.city = city;
        this.placeName = placeName;
        this.placeDescription = placeDescription;
        this.managerSurname = managerSurname;
        this.managerName = managerName;
        this.availableSeats = availableSeats;
        this.price = price;
        this.date = date;
        this.time = time;
        this.singers = singers;
        this.urlImage = urlImage;
        this.placeUrlImage = placeUrlImage;
    }

    public static EventResponse fromEntity(Event event){
        return fromEntity(event, List.of());
    }

    public static EventResponse fromEntity(Event event, List<SingerInfo> singers){
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getPlace().getCity(),
                event.getPlace().getName(),
                event.getPlace().getDescription(),
                event.getManager().getName(),
                event.getManager().getSurname(),
                event.getAvailableSeats(),
                event.getPrice(),
                event.getDate(),
                event.getTime(),
                singers,
                event.getUrlImage(),
                event.getPlace().getUrlImage()
        );
    }
}
