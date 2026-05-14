package com.gestion.retours.repository;

import com.gestion.retours.entity.HistoriqueRetour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HistoriqueRetourRepository extends JpaRepository<HistoriqueRetour, Long> {
    List<HistoriqueRetour> findByRetourProduitId(Long retourProduitId);

    List<HistoriqueRetour> findByRetourProduit_Utilisateur_Id(Long utilisateurId);
}

