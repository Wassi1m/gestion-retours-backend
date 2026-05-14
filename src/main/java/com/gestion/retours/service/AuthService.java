package com.gestion.retours.service;

import com.gestion.retours.dto.AuthResponse;
import com.gestion.retours.dto.LoginRequest;
import com.gestion.retours.dto.RegisterRequest;
import com.gestion.retours.entity.Utilisateur;
import com.gestion.retours.repository.UtilisateurRepository;
import com.gestion.retours.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long jwtExpirationMs;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.jwt.expiration-ms:86400000}") long jwtExpirationMs) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.findByEmail(request.getEmail().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(request.getNom().trim());
        u.setEmail(request.getEmail().trim().toLowerCase());
        u.setRole("CLIENT");
        u.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        utilisateurRepository.save(u);
        return buildAuthResponse(u);
    }

    public AuthResponse login(LoginRequest request) {
        Utilisateur u = utilisateurRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));
        if (u.getPasswordHash() == null || u.getPasswordHash().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mot de passe non initialisé pour ce compte");
        }
        if (!passwordEncoder.matches(request.getPassword(), u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides");
        }
        return buildAuthResponse(u);
    }

    private AuthResponse buildAuthResponse(Utilisateur u) {
        String token = jwtService.generateToken(u.getId(), u.getEmail(), u.getRole());
        return new AuthResponse(token, jwtExpirationMs, u.getId(), u.getNom(), u.getEmail(), u.getRole());
    }
}
