package com.gestion.retours.repository;

import com.gestion.retours.entity.StockProduit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockProduitRepository extends JpaRepository<StockProduit, Long> {
    Optional<StockProduit> findByReferenceProduitIgnoreCase(String referenceProduit);
}
