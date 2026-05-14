package com.gestion.retours.repository;

import com.gestion.retours.entity.NonConformite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NonConformiteRepository extends JpaRepository<NonConformite, Long> {
    List<NonConformite> findByRetourProduitId(Long retourProduitId);
    List<NonConformite> findByRetourProduit_Utilisateur_Id(Long utilisateurId);
}

