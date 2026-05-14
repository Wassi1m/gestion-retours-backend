package com.gestion.retours.service;

import com.gestion.retours.entity.StockProduit;
import com.gestion.retours.repository.StockProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockService {

    private final StockProduitRepository stockProduitRepository;

    public StockService(StockProduitRepository stockProduitRepository) {
        this.stockProduitRepository = stockProduitRepository;
    }

    public List<StockProduit> lister() {
        return stockProduitRepository.findAll();
    }

    /**
     * Lorsqu'un retour est validé (résolu), le produit réintègre le stock logique.
     */
    @Transactional
    public void incrementerPourProduit(String nomProduit, int delta) {
        if (nomProduit == null || nomProduit.isBlank() || delta == 0) {
            return;
        }
        String ref = nomProduit.trim();
        StockProduit stock = stockProduitRepository.findByReferenceProduitIgnoreCase(ref)
                .orElseGet(() -> {
                    StockProduit s = new StockProduit();
                    s.setReferenceProduit(ref);
                    s.setQuantiteStock(0);
                    return s;
                });
        stock.setQuantiteStock(Math.max(0, stock.getQuantiteStock() + delta));
        stockProduitRepository.save(stock);
    }

    @Transactional
    public StockProduit ajuster(Long id, int nouvelleQuantite) {
        StockProduit s = stockProduitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock introuvable"));
        s.setQuantiteStock(Math.max(0, nouvelleQuantite));
        return stockProduitRepository.save(s);
    }
}
