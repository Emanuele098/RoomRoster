package com.example.roomroster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RoomRosterApplication {

    public static void main(String[] args) {
        SpringApplication.run(RoomRosterApplication.class, args);
    }
}