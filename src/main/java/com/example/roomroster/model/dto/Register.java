package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.Role;
import com.example.roomroster.model.entity.Users;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Register {
    private String name;
    private String surname;

    @Email
    private String email;
    private String password;

    public Users toEntity(String passwordHash) {
        Users entity = new Users();
        entity.setName(this.name);
        entity.setSurname(this.surname);
        entity.setEmail(this.email);
        entity.setPassword(passwordHash);
        entity.setRole(Role.CLIENTE);
        return entity;
    }
}