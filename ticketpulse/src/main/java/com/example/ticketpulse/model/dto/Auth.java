package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Auth {

    private String token;
    private String email;
    private Role role;
    private long expiresInMs;

    public Auth(){}

    public Auth(String token, String email, Role role, long expiresInMs){
        this.token = token;
        this.email = email;
        this.role = role;
        this.expiresInMs = expiresInMs;
    }
}
