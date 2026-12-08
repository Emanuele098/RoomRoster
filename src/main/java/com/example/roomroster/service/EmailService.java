package com.example.roomroster.service;

import com.example.roomroster.model.entity.Reservation;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public void sendConfirmationNotice(Reservation reservation) {
        String userEmail = reservation.getUser().getEmail();
        String roomNumber = reservation.getRoom().getRoomNumber();
        Long resId = reservation.getId();
        float balance = Math.round((reservation.getTotalPrice() - reservation.getDepositAmount()) * 100.0f) / 100.0f;

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(userEmail);
            helper.setSubject("Voucher Prenotazione - RoomRoster");

            String htmlContent = "<h2>Grazie per la tua prenotazione!</h2>" +
                    "<p>Il pagamento della caparra è confermato.</p>" +
                    "<p><strong>Numero prenotazione:</strong> #" + resId + "</p>" +
                    "<p><strong>Camera:</strong> " + roomNumber + " (" + reservation.getRoom().getType() + ")</p>" +
                    "<p><strong>Date:</strong> dal " + reservation.getCheckIn() + " al " + reservation.getCheckOut() + "</p>" +
                    "<p><strong>Caparra versata:</strong> " + reservation.getDepositAmount() + " &euro;</p>" +
                    "<p><strong>Saldo da pagare:</strong> " + balance + " &euro;</p>" +
                    "<p>Comunica il numero di prenotazione alla reception al momento del check-in.</p>";

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            log.info("Email voucher inviata con successo a {}", userEmail);

        } catch (MessagingException e) {
            log.error("Errore invio email voucher: {}", e.getMessage());
        }
    }

    public void sendCancellationNotice(Reservation reservation) {
        String userEmail = reservation.getUser().getEmail();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Prenotazione Annullata - RoomRoster");
        message.setText("Gentile cliente,\n\nLa tua prenotazione #" + reservation.getId() +
                " per la camera " + reservation.getRoom().getRoomNumber() +
                " è stata annullata con successo.\n\nCordiali saluti,\nRoomRoster");

        try {
            mailSender.send(message);
            log.info("Email di cancellazione inviata a {}", userEmail);
        } catch (Exception e) {
            log.error("Errore invio email cancellazione: {}", e.getMessage());
        }
    }
}