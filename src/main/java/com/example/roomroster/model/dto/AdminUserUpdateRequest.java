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
public class AdminUserUpdateRequest {
    private String name;
    private String surname;
    private String email;
    private String password;
    private Role role;
}
