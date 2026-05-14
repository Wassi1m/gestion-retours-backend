package com.gestion.retours.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "retour_produit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RetourProduit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String produit;

    @Column(nullable = false)
    private String client;

    @Column(nullable = false)
    private String raison;

    @Column(name = "etat_traitement")
    private String etatTraitement; // EN_ATTENTE, EN_COURS, RESOLU, REJETE

    @Column(name = "date_retour")
    private LocalDateTime dateRetour;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "retourProduit", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<NonConformite> nonConformites = new ArrayList<>();

    @OneToMany(mappedBy = "retourProduit", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<HistoriqueRetour> historiques = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (dateRetour == null) {
            dateRetour = LocalDateTime.now();
        }
        if (etatTraitement == null) {
            etatTraitement = "EN_ATTENTE";
        }
    }
}

