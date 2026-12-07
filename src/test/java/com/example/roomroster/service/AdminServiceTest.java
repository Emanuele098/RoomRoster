package com.example.roomroster.service;

import com.example.roomroster.model.dto.AdminUserUpdateRequest;
import com.example.roomroster.model.dto.UsersResponse;
import com.example.roomroster.model.entity.Role;
import com.example.roomroster.model.entity.Users;
import com.example.roomroster.repository.UsersRepo;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdminServiceTest {

    private AdminService createAdminService(Users existingUser) {
        UsersRepo usersRepo = (UsersRepo) Proxy.newProxyInstance(
                UsersRepo.class.getClassLoader(),
                new Class<?>[]{UsersRepo.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findById" -> existingUser.getId().equals(args[0]) ? Optional.of(existingUser) : Optional.empty();
                    case "existsByEmail" -> false;
                    case "save" -> args[0];
                    default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );

        PasswordEncoder encoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "encoded:" + rawPassword;
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return ("encoded:" + rawPassword).equals(encodedPassword);
            }
        };

        return new AdminService(usersRepo, null, null, null, null, null, encoder);
    }

    @Test
    void updateUserAllowsPromotingClientToAdminAndDemotingOtherAdmin() {
        Users user = new Users();
        user.setId(2L);
        user.setName("Mario");
        user.setSurname("Rossi");
        user.setEmail("mario@test.it");
        user.setRole(Role.CLIENTE);

        AdminService adminService = createAdminService(user);

        AdminUserUpdateRequest promoteReq = new AdminUserUpdateRequest();
        promoteReq.setName("Mario");
        promoteReq.setSurname("Rossi");
        promoteReq.setEmail("mario@test.it");
        promoteReq.setRole(Role.AMMINISTRATORE);

        UsersResponse promoted = adminService.updateUser(2L, promoteReq, 1L);
        assertEquals(Role.AMMINISTRATORE, promoted.getRole());

        AdminUserUpdateRequest demoteReq = new AdminUserUpdateRequest();
        demoteReq.setName("Mario");
        demoteReq.setSurname("Rossi");
        demoteReq.setEmail("mario@test.it");
        demoteReq.setRole(Role.RECEPTIONIST);

        UsersResponse demoted = adminService.updateUser(2L, demoteReq, 1L);
        assertEquals(Role.RECEPTIONIST, demoted.getRole());
    }

    @Test
    void updateUserRejectsEditingOwnAccount() {
        Users self = new Users();
        self.setId(1L);
        self.setRole(Role.AMMINISTRATORE);

        AdminService adminService = createAdminService(self);
        AdminUserUpdateRequest req = new AdminUserUpdateRequest();
        req.setName("Admin");
        req.setSurname("Uno");
        req.setEmail("admin@test.it");
        req.setRole(Role.CLIENTE);

        assertThrows(IllegalStateException.class, () -> adminService.updateUser(1L, req, 1L));
        assertThrows(IllegalStateException.class, () -> adminService.updateUserRole(1L, Role.CLIENTE, 1L));
    }
}
