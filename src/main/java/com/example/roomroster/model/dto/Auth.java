package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Auth {
    private String token;
    private String email;
    private Role role;
    private long expiresInMs;
}