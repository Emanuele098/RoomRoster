package com.example.ticketpulse.service;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.dto.PromotionRequest;
import com.example.ticketpulse.model.dto.PromotionResponse;
import com.example.ticketpulse.model.entity.Promotion;
import com.example.ticketpulse.model.entity.PromotionStatus;
import com.example.ticketpulse.model.entity.Role;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.repository.PromotionRepo;
import com.example.ticketpulse.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionService {

    private static final Logger log = LoggerFactory.getLogger(PromotionService.class);

    private PromotionRepo promotionRepo;
    private UsersRepo usersRepo;

    private JavaMailSender mailSender;
    private EmailService emailService;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    public PromotionService(PromotionRepo promotionRepo, UsersRepo usersRepo, JavaMailSender mailSender){
        this.promotionRepo = promotionRepo;
        this.usersRepo = usersRepo;
        this.mailSender = mailSender;
    }

    @Transactional
    public PromotionResponse createRequest(PromotionRequest request,Long idu){

        log.info("L'utente {} ha richiesto la promozione a MANAGER",idu);

        Users user = usersRepo.findById(idu).
                orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: "+idu));

        if(user.getPermit() == Role.manager)
            throw new IllegalStateException("Sei già un manager");

        if(promotionRepo.existsByUserIdAndStatus(idu, PromotionStatus.pending))
            throw new IllegalStateException("Hai già inviato una richiesta");

        Promotion promotion = request.toEntity(user);
        promotionRepo.save(promotion);

        log.info("Richiesta di promozione creata da utente {} per organizzazione '{}'", idu, request.getOrganizationName());

        sendEmailAdmin(promotion);

        return PromotionResponse.fromEntity(promotion);
    }

    private void sendEmailAdmin(Promotion promotion) {
        String approveLink = baseUrl + "/api/promotion/approve?token=" + promotion.getToken();
        String rejectLink = baseUrl + "/api/promotion/reject?token=" + promotion.getToken();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(adminEmail);
        message.setSubject("Nuova richiesta di promozione a Manager - TicketPulse");
        message.setText(
                "L'utente " + promotion.getUser().getEmail() + " ha richiesto di diventare manager.\n\n" +
                        "Organizzazione: " + promotion.getOrganizationName() + "\n" +
                        "Motivazione: " + promotion.getMotivation() + "\n\n" +
                        "Approva: " + approveLink + "\n" +
                        "Rifiuta: " + rejectLink
        );

        mailSender.send(message);
        log.info("Email inviata all'admin per la richiesta {}", promotion.getId());
    }

    @Transactional
    public String approve(String token) {
        Promotion request = promotionRepo.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Richiesta non trovata o già gestita"));

        if (request.getStatus() != PromotionStatus.pending) {
            throw new IllegalStateException("Questa richiesta è già stata gestita");
        }

        Users user = request.getUser();
        user.setPermit(Role.manager);
        usersRepo.save(user);

        request.setStatus(PromotionStatus.approved);
        promotionRepo.save(request);

        log.info("Richiesta {} approvata: utente {} promosso a MANAGER", request.getId(), user.getId());

        emailService.promotionApproved(user.getEmail());

        return "Utente promosso a MANAGER con successo";
    }

    @Transactional
    public String reject(String token) {
        Promotion request = promotionRepo.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Richiesta non trovata o già gestita"));

        if (request.getStatus() != PromotionStatus.pending) {
            throw new IllegalStateException("Questa richiesta è già stata gestita");
        }

        request.setStatus(PromotionStatus.rejected);
        promotionRepo.save(request);

        log.info("Richiesta {} rifiutata", request.getId());

        emailService.promotionRejected(request.getUser().getEmail());

        return "Richiesta rifiutata";
    }

}
