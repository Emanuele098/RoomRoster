package com.example.roomroster.repository;

import com.example.roomroster.model.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepo extends JpaRepository<Users, Long> {

    // Trova un utente tramite l'email (fondamentale per il login e JWT)
    Optional<Users> findByEmail(String email);

    // Verifica se un'email è già registrata (per la registrazione)
    boolean existsByEmail(String email);
}