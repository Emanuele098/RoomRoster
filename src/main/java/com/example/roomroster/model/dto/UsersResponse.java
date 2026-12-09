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
public class UsersResponse {
    private Long id;
    private String name;
    private String surname;
    private String email;
    private Role role;

    public static UsersResponse fromEntity(Users user) {
        return new UsersResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                user.getRole()
        );
    }
}