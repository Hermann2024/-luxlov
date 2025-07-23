package com.luxlov.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendVerificationEmail(String email, String verificationCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Vérification de votre compte LuxLov");
        message.setText("Votre code de vérification est : " + verificationCode + 
                       "\n\nCe code expirera dans 10 minutes." +
                       "\n\nSi vous n'avez pas créé de compte, ignorez cet email.");
        
        mailSender.send(message);
    }
    
    public void sendPasswordResetEmail(String email, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Réinitialisation de mot de passe - LuxLov");
        message.setText("Vous avez demandé la réinitialisation de votre mot de passe." +
                       "\n\nVotre token de réinitialisation est : " + resetToken +
                       "\n\nCe token expirera dans 1 heure." +
                       "\n\nSi vous n'avez pas demandé cette réinitialisation, ignorez cet email.");
        
        mailSender.send(message);
    }
    
    public void sendWelcomeEmail(String email, String firstName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Bienvenue sur LuxLov !");
        message.setText("Bonjour " + firstName + ",\n\n" +
                       "Bienvenue sur LuxLov, votre application de rencontre africaine !\n\n" +
                       "Nous sommes ravis de vous compter parmi nos membres.\n\n" +
                       "Commencez dès maintenant à découvrir de nouvelles personnes !\n\n" +
                       "L'équipe LuxLov");
        
        mailSender.send(message);
    }
} 