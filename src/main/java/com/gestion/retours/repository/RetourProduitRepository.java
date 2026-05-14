package com.gestion.retours.repository;

import com.gestion.retours.entity.RetourProduit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RetourProduitRepository extends JpaRepository<RetourProduit, Long> {
    List<RetourProduit> findByEtatTraitement(String etatTraitement);

    List<RetourProduit> findByUtilisateur_IdOrderByDateRetourDesc(Long utilisateurId);

    List<RetourProduit> findByClient(String client);
}
