package com.gestion.retours.controller;

import com.gestion.retours.annotation.LoggedApi;
import com.gestion.retours.entity.HistoriqueRetour;
import com.gestion.retours.entity.RetourProduit;
import com.gestion.retours.repository.HistoriqueRetourRepository;
import com.gestion.retours.repository.RetourProduitRepository;
import com.gestion.retours.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@LoggedApi("Historiques")
@RequestMapping("/api/historiques")
public class HistoriqueRetourController {

    private final HistoriqueRetourRepository historiqueRetourRepository;
    private final RetourProduitRepository retourProduitRepository;

    public HistoriqueRetourController(
            HistoriqueRetourRepository historiqueRetourRepository,
            RetourProduitRepository retourProduitRepository) {
        this.historiqueRetourRepository = historiqueRetourRepository;
        this.retourProduitRepository = retourProduitRepository;
    }

    @GetMapping
    public ResponseEntity<List<HistoriqueRetour>> getAllHistoriques(@AuthenticationPrincipal UserPrincipal user) {
        if (user.isStaff()) {
            return ResponseEntity.ok(historiqueRetourRepository.findAll());
        }
        return ResponseEntity.ok(historiqueRetourRepository.findByRetourProduit_Utilisateur_Id(user.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistoriqueRetour> getHistoriqueById(@PathVariable Long id) {
        return historiqueRetourRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<HistoriqueRetour> createHistorique(@RequestBody HistoriqueRetour historique) {
        return ResponseEntity.ok(historiqueRetourRepository.save(historique));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<HistoriqueRetour> updateHistorique(@PathVariable Long id, @RequestBody HistoriqueRetour body) {
        return historiqueRetourRepository.findById(id).map(h -> {
            h.setRetour(body.getRetour());
            h.setAction(body.getAction());
            return ResponseEntity.ok(historiqueRetourRepository.save(h));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/retour/{retourId}")
    public ResponseEntity<List<HistoriqueRetour>> getHistoriquesByRetour(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long retourId) {
        RetourProduit retour = retourProduitRepository.findById(retourId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (user.isClient()) {
            if (retour.getUtilisateur() == null || !user.id().equals(retour.getUtilisateur().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }
        return ResponseEntity.ok(historiqueRetourRepository.findByRetourProduitId(retourId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<Void> deleteHistorique(@PathVariable Long id) {
        historiqueRetourRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
