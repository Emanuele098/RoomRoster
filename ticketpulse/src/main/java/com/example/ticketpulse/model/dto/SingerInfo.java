package com.example.ticketpulse.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SingerInfo {
    private Long id;
    private String name;
    private String description;
    private String urlImage;
}