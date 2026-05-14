package com.gestion.retours.config;

import com.gestion.retours.entity.RetourProduit;
import com.gestion.retours.entity.StockProduit;
import com.gestion.retours.entity.Utilisateur;
import com.gestion.retours.repository.RetourProduitRepository;
import com.gestion.retours.repository.StockProduitRepository;
import com.gestion.retours.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    /** Mots de passe par défaut (démo) — à changer en production */
    public static final String DEFAULT_ADMIN_PASSWORD = "Admin123!";
    public static final String DEFAULT_QUALITE_PASSWORD = "Qualite123!";
    public static final String DEFAULT_CLIENT_PASSWORD = "Client123!";

    @Bean
    CommandLineRunner initializeData(
            UtilisateurRepository utilisateurRepo,
            RetourProduitRepository retourRepo,
            StockProduitRepository stockRepo,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (utilisateurRepo.count() == 0) {
                Utilisateur user1 = new Utilisateur();
                user1.setNom("Admin");
                user1.setEmail("admin@example.com");
                user1.setRole("ADMIN");
                user1.setPasswordHash(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD));
                utilisateurRepo.save(user1);

                Utilisateur user2 = new Utilisateur();
                user2.setNom("Service Qualité");
                user2.setEmail("qualite@example.com");
                user2.setRole("QUALITE");
                user2.setPasswordHash(passwordEncoder.encode(DEFAULT_QUALITE_PASSWORD));
                utilisateurRepo.save(user2);

                Utilisateur user3 = new Utilisateur();
                user3.setNom("Client démo");
                user3.setEmail("client@example.com");
                user3.setRole("CLIENT");
                user3.setPasswordHash(passwordEncoder.encode(DEFAULT_CLIENT_PASSWORD));
                utilisateurRepo.save(user3);
            }

            for (Utilisateur u : utilisateurRepo.findAll()) {
                if (u.getPasswordHash() == null || u.getPasswordHash().isBlank()) {
                    String raw = switch (u.getRole() != null ? u.getRole().toUpperCase() : "CLIENT") {
                        case "ADMIN" -> DEFAULT_ADMIN_PASSWORD;
                        case "QUALITE" -> DEFAULT_QUALITE_PASSWORD;
                        default -> DEFAULT_CLIENT_PASSWORD;
                    };
                    u.setPasswordHash(passwordEncoder.encode(raw));
                    utilisateurRepo.save(u);
                }
            }

            Utilisateur client = utilisateurRepo.findByEmail("client@example.com").orElse(null);

            if (retourRepo.count() == 0 && client != null) {
                RetourProduit retour1 = new RetourProduit();
                retour1.setProduit("Laptop Dell XPS 15");
                retour1.setClient("Entreprise ABC");
                retour1.setRaison("Écran défectueux");
                retour1.setEtatTraitement("EN_ATTENTE");
                retour1.setUtilisateur(client);
                retourRepo.save(retour1);

                RetourProduit retour2 = new RetourProduit();
                retour2.setProduit("Souris Logitech");
                retour2.setClient("Entité XYZ");
                retour2.setRaison("Bouton gauche ne répond pas");
                retour2.setEtatTraitement("EN_COURS");
                retour2.setUtilisateur(client);
                retourRepo.save(retour2);

                RetourProduit retour3 = new RetourProduit();
                retour3.setProduit("Clavier Mécanique");
                retour3.setClient("Startup Tech");
                retour3.setRaison("Plusieurs touches ne fonctionnent pas");
                retour3.setEtatTraitement("RESOLU");
                retour3.setUtilisateur(client);
                retourRepo.save(retour3);
            }

            if (stockRepo.count() == 0) {
                seedStock(stockRepo, "Laptop Dell XPS 15", 12);
                seedStock(stockRepo, "Souris Logitech", 80);
                seedStock(stockRepo, "Clavier Mécanique", 45);
            }
        };
    }

    private void seedStock(StockProduitRepository stockRepo, String ref, int qty) {
        StockProduit s = new StockProduit();
        s.setReferenceProduit(ref);
        s.setQuantiteStock(qty);
        stockRepo.save(s);
    }
}
