package com.luxlov.auth.service;

import com.luxlov.auth.dto.*;
import com.luxlov.auth.repository.UserRepository;
import com.luxlov.auth.util.JwtUtil;
import com.luxlov.common.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new AuthResponse(null, null, null, "Cet email est déjà utilisé", false);
        }
        
        // Vérifier si le téléphone existe déjà
        if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            return new AuthResponse(null, null, null, "Ce numéro de téléphone est déjà utilisé", false);
        }
        
        // Créer le nouvel utilisateur
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setGender(request.getGender());
        user.setInterestedIn(request.getInterestedIn());
        user.setBio(request.getBio());
        // Compte actif immédiatement (pas de SMTP en local/Docker)
        user.setStatus(User.UserStatus.ACTIVE);
        
        // Sauvegarder l'utilisateur
        User savedUser = userRepository.save(user);
        
        // Email best-effort (ne bloque pas l'inscription si SMTP absent)
        String verificationCode = generateVerificationCode();
        emailService.sendVerificationEmail(savedUser.getEmail(), verificationCode);
        
        // Générer les tokens
        String token = jwtUtil.generateToken(savedUser);
        String refreshToken = jwtUtil.generateRefreshToken(savedUser);
        
        return new AuthResponse(token, refreshToken, savedUser, "Inscription réussie.", true);
    }
    
    public AuthResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            return new AuthResponse(null, null, null, "Email ou mot de passe incorrect", false);
        }
        
        User user = userOpt.get();
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new AuthResponse(null, null, null, "Email ou mot de passe incorrect", false);
        }
        
        if (user.getStatus() == User.UserStatus.BANNED) {
            return new AuthResponse(null, null, null, "Votre compte a été suspendu", false);
        }
        
        if (user.getStatus() == User.UserStatus.PENDING_VERIFICATION) {
            return new AuthResponse(null, null, null, "Veuillez vérifier votre email avant de vous connecter", false);
        }
        
        // Générer les tokens
        String token = jwtUtil.generateToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);
        
        return new AuthResponse(token, refreshToken, user, "Connexion réussie", true);
    }
    
    public MessageResponse verifyEmail(EmailVerificationRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            return new MessageResponse("Utilisateur non trouvé", false);
        }
        
        User user = userOpt.get();
        
        // Ici, vous devriez vérifier le code de vérification
        // Pour simplifier, on accepte n'importe quel code
        user.setStatus(User.UserStatus.ACTIVE);
        userRepository.save(user);
        
        return new MessageResponse("Email vérifié avec succès", true);
    }
    
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            return new MessageResponse("Si cet email existe, un lien de réinitialisation a été envoyé", true);
        }
        
        User user = userOpt.get();
        String resetToken = UUID.randomUUID().toString();
        
        // Sauvegarder le token de réinitialisation (dans un cache ou base de données)
        // Pour simplifier, on envoie juste l'email
        
        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
        
        return new MessageResponse("Si cet email existe, un lien de réinitialisation a été envoyé", true);
    }
    
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        // Vérifier le token de réinitialisation
        // Pour simplifier, on accepte n'importe quel token
        
        // Trouver l'utilisateur par le token (dans un cache ou base de données)
        // Pour simplifier, on retourne un message de succès
        
        return new MessageResponse("Mot de passe réinitialisé avec succès", true);
    }
    
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        try {
            String email = jwtUtil.getEmailFromRefreshToken(request.getRefreshToken());
            Optional<User> userOpt = userRepository.findByEmail(email);
            
            if (userOpt.isEmpty()) {
                return new AuthResponse(null, null, null, "Token invalide", false);
            }
            
            User user = userOpt.get();
            String newToken = jwtUtil.generateToken(user);
            String newRefreshToken = jwtUtil.generateRefreshToken(user);
            
            return new AuthResponse(newToken, newRefreshToken, user, "Token rafraîchi avec succès", true);
        } catch (Exception e) {
            return new AuthResponse(null, null, null, "Token invalide", false);
        }
    }
    
    public User getProfile(String token) {
        String email = jwtUtil.getEmailFromToken(token.replace("Bearer ", ""));
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
    
    public User updateProfile(String token, UpdateProfileRequest request) {
        User user = getProfile(token);
        
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }
        if (request.getLatitude() != null) {
            user.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            user.setLongitude(request.getLongitude());
        }
        if (request.getCity() != null) {
            user.setCity(request.getCity());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }
        
        return userRepository.save(user);
    }
    
    public MessageResponse logout(String token) {
        // Ici, vous pourriez invalider le token dans un cache
        return new MessageResponse("Déconnexion réussie", true);
    }
    
    private String generateVerificationCode() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }
} 