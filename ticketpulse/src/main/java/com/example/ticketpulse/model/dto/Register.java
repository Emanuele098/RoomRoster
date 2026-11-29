package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Role;
import com.example.ticketpulse.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Register {

    private String name;
    private String surname;
    private String email;
    private String password;

    public Register(){}

    public Users toEntity(String passwordHash){
        Users entity = new Users();
        entity.setEmail(this.email);
        entity.setName(this.name);
        entity.setSurname(this.surname);
        entity.setPassword(passwordHash);
        entity.setPermit(Role.user);
        return entity;
    }


}
