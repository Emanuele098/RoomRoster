package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.Role;
import com.example.roomroster.model.entity.Users;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Register {

    private String name;
    private String surname;
    private String email;
    private String password;
    private Role role;

    public Register() {}

    public Users toEntity(String passwordHash) {
        Users entity = new Users();
        entity.setName(this.name);
        entity.setSurname(this.surname);
        entity.setEmail(this.email);
        entity.setPassword(passwordHash);
        entity.setRole(this.role != null ? this.role : Role.CLIENTE);
        return entity;
    }
}