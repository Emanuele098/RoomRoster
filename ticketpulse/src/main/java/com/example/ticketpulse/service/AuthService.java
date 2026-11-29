package com.example.ticketpulse.service;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.dto.Auth;
import com.example.ticketpulse.model.dto.Login;
import com.example.ticketpulse.model.dto.Register;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.repository.UsersRepo;
import com.example.ticketpulse.security.JwtService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@AllArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private JwtService jwtService;
    private UsersRepo usersRepo;
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Auth register(Register request){
        log.info("Richiesta di registrazione con email {}",request.getEmail());

        if(usersRepo.existsByEmail(request.getEmail()))
            throw new IllegalStateException("Esiste già un account con questa email");

        String passwordHash = passwordEncoder.encode(request.getPassword());
        Users user = request.toEntity(passwordHash);
        usersRepo.save(user);

        log.info("Registrazione andata a buon fine per il nuovo utente {}",user.getId());

        String token = jwtService.generateToken(user);

        return new Auth(token,user.getEmail(),user.getPermit(), jwtService.getExpiration());
    }

    @Transactional(readOnly = true)
    public Auth login(Login request){
        log.info("Richiesta di login con email {}", request.getEmail());

        Users user = usersRepo.findByEmail(request.getEmail())
                .orElseThrow(() ->{
                    log.warn("Login fallito, email {} non trovata", request.getEmail());
                    return new IllegalStateException("Credenziali non valide");
                });

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            log.warn("Login fallito, la password errata per l'utente con email", request.getEmail());
            throw new IllegalStateException("Credenziali non valide");
        }

        log.info("Login riuscito per l'email {}",user.getEmail());

        String token = jwtService.generateToken(user);

        return new Auth(token,user.getEmail(),user.getPermit(),jwtService.getExpiration());
    }
}
