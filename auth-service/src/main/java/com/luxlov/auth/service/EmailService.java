package com.luxlov.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String email, String verificationCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Vérification de votre compte Veloura");
        message.setText("Votre code de vérification est : " + verificationCode +
                       "\n\nCe code expirera dans 10 minutes." +
                       "\n\nSi vous n'avez pas créé de compte, ignorez cet email.");

        sendSafely(message, email, "vérification");
    }

    public void sendPasswordResetEmail(String email, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Réinitialisation de mot de passe - Veloura");
        message.setText("Vous avez demandé la réinitialisation de votre mot de passe." +
                       "\n\nVotre token de réinitialisation est : " + resetToken +
                       "\n\nCe token expirera dans 1 heure." +
                       "\n\nSi vous n'avez pas demandé cette réinitialisation, ignorez cet email.");

        sendSafely(message, email, "réinitialisation");
    }

    public void sendWelcomeEmail(String email, String firstName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Bienvenue sur Veloura !");
        message.setText("Bonjour " + firstName + ",\n\n" +
                       "Bienvenue sur Veloura.\n\n" +
                       "Nous sommes ravis de vous compter parmi nos membres.\n\n" +
                       "L'équipe Veloura");

        sendSafely(message, email, "bienvenue");
    }

    private void sendSafely(SimpleMailMessage message, String email, String kind) {
        try {
            mailSender.send(message);
        } catch (MailException ex) {
            log.warn("Email {} non envoyé à {} (SMTP indisponible) : {}", kind, email, ex.getMessage());
        }
    }
}
