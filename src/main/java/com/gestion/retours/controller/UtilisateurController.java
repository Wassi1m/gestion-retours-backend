package com.gestion.retours.controller;

import com.gestion.retours.annotation.LoggedApi;
import com.gestion.retours.dto.UtilisateurCreateDto;
import com.gestion.retours.entity.Utilisateur;
import com.gestion.retours.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@LoggedApi("Utilisateurs")
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurController(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<List<Utilisateur>> getAllUtilisateurs() {
        return ResponseEntity.ok(utilisateurRepository.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<Utilisateur> getUtilisateurById(@PathVariable Long id) {
        return utilisateurRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Utilisateur> createUtilisateur(@Valid @RequestBody UtilisateurCreateDto dto) {
        if (utilisateurRepository.findByEmail(dto.getEmail().trim().toLowerCase()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }
        Utilisateur u = new Utilisateur();
        u.setNom(dto.getNom().trim());
        u.setEmail(dto.getEmail().trim().toLowerCase());
        u.setRole(dto.getRole().trim().toUpperCase());
        u.setPasswordHash(passwordEncoder.encode(dto.getMotDePasse()));
        return ResponseEntity.ok(utilisateurRepository.save(u));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Utilisateur> updateUtilisateur(@PathVariable Long id, @RequestBody Utilisateur utilisateurDetails) {
        return utilisateurRepository.findById(id).map(utilisateur -> {
            utilisateur.setNom(utilisateurDetails.getNom());
            utilisateur.setEmail(utilisateurDetails.getEmail());
            utilisateur.setRole(utilisateurDetails.getRole());
            return ResponseEntity.ok(utilisateurRepository.save(utilisateur));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUtilisateur(@PathVariable Long id) {
        utilisateurRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
