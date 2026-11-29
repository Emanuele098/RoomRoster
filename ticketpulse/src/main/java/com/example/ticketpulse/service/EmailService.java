package com.example.ticketpulse.service;

import lombok.RequiredArgsConstructor;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void refundApproved(String userEmail, String eventName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Rimborso confermato - TicketPulse");
        message.setText("Il rimborso per l'evento '" + eventName + "' è stato elaborato con successo. " +
                "L'importo tornerà sul metodo di pagamento originale entro alcuni giorni lavorativi.");
        mailSender.send(message);
    }

    public void refundRejected(String userEmail, String eventName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Cancellazione non disponibile - TicketPulse");
        message.setText("Non è possibile cancellare/rimborsare la prenotazione per l'evento '" + eventName +
                "': la data dell'evento è troppo vicina (meno di 14 giorni). " +
                "La prenotazione resta confermata.");
        mailSender.send(message);
    }

    public void reservationComplete(String userEmail, String eventName, Long ide, Long idu) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(userEmail);
            helper.setSubject("Prenotazione avvenuta con successo - TicketPulse");

            String ticketCode = "EV-" + ide + "-US-" + idu;

            String qrCodeUrl = "https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=" + ticketCode;

            String htmlContent = "<div style=\"font-family: Arial, sans-serif;\">" +
                    "<h2>Grazie per il tuo acquisto!</h2>" +
                    "<p>Il pagamento per la prenotazione dell'evento <strong>" + eventName + "</strong> è avvenuto con successo.</p>" +
                    "<p>Mostra questo QR code all'ingresso:</p>" +
                    "<img src=\"" + qrCodeUrl + "\" alt=\"QR Code Biglietto\" style=\"border:1px solid #ccc; padding:10px;\"/>" +
                    "<p>Codice Prenotazione: <code>" + ticketCode + "</code></p>" +
                    "</div>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("Errore durante l'invio dell'email con il biglietto", e);
        }
    }

    public void promotionRejected(String userEmail){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Promozione rifiutata -TicketPulse");
        message.setText("La vostra richiesta di diventare Manager è stata rifiutata");
        mailSender.send(message);
    }

    public void promotionApproved(String userEmail){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Promozione approvata -TicketPulse");
        message.setText("La vostra richiesta di diventare Manager è stata approvata");
        mailSender.send(message);
    }

    public void question(String userEmail, String managerEmail, String eventName, String question){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(managerEmail);
        message.setSubject("Domanda da parte di un Utente -TicketPulse");
        message.setText("L'utente con email "+userEmail+" per quanto riguarda l'evento "+eventName+" ha domandato:\n"
                +question+"\n rispondi gentilmente il prima possibile");
        mailSender.send(message);
    }
}