package com.gestion.retours.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "non_conformite")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class NonConformite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String gravite; // BASSE, MOYENNE, HAUTE

    @Column(name = "date_detection")
    private LocalDateTime dateDetection;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "retour_produit_id", nullable = false)
    private RetourProduit retourProduit;

    @PrePersist
    protected void onCreate() {
        if (dateDetection == null) {
            dateDetection = LocalDateTime.now();
        }
    }
}

