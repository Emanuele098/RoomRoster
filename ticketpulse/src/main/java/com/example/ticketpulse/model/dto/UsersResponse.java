package com.example.ticketpulse.model.dto;

import com.example.ticketpulse.model.entity.Role;
import com.example.ticketpulse.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsersResponse {

    private String name;
    private String surname;
    private String email;
    private Role permit;

    public UsersResponse(){}

    public UsersResponse(String name, String surname, String email, Role permit){
        this.name = name;
        this.surname  = surname;
        this.email = email;
        this.permit = permit;
    }

    public static UsersResponse fromEntity(Users entity){
        return new UsersResponse(
                entity.getName(),
                entity.getSurname(),
                entity.getEmail(),
                entity.getPermit()
        );
    }
}
