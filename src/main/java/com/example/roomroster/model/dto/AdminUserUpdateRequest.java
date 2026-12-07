package com.example.roomroster.model.dto;

import com.example.roomroster.model.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserUpdateRequest {
    private String name;
    private String surname;
    private String email;
    private String password;
    private Role role;
}
