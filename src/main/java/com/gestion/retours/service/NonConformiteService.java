package com.gestion.retours.service;

import com.gestion.retours.dto.NonConformiteCreateRequest;
import com.gestion.retours.entity.NonConformite;
import com.gestion.retours.entity.RetourProduit;
import com.gestion.retours.repository.NonConformiteRepository;
import com.gestion.retours.repository.RetourProduitRepository;
import com.gestion.retours.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class NonConformiteService {

    private final NonConformiteRepository nonConformiteRepository;
    private final RetourProduitRepository retourProduitRepository;

    public NonConformiteService(NonConformiteRepository nonConformiteRepository,
                                RetourProduitRepository retourProduitRepository) {
        this.nonConformiteRepository = nonConformiteRepository;
        this.retourProduitRepository = retourProduitRepository;
    }

    public List<NonConformite> findAll(UserPrincipal user) {
        if (user.isStaff()) {
            return nonConformiteRepository.findAll();
        }
        return nonConformiteRepository.findByRetourProduit_Utilisateur_Id(user.id());
    }

    public Optional<NonConformite> findById(Long id, UserPrincipal user) {
        Optional<NonConformite> opt = nonConformiteRepository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        if (user.isClient() && !canClientSee(opt.get(), user)) {
            return Optional.empty();
        }
        return opt;
    }

    @Transactional
    public NonConformite create(NonConformiteCreateRequest req, UserPrincipal user) {
        RetourProduit retour = retourProduitRepository.findById(req.getRetourProduitId())
                .orElseThrow(() -> new IllegalArgumentException("Retour produit introuvable"));
        if (user.isClient()) {
            if (retour.getUtilisateur() == null || !user.id().equals(retour.getUtilisateur().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce retour ne vous appartient pas");
            }
        }
        NonConformite n = new NonConformite();
        n.setDescription(req.getDescription());
        n.setGravite(req.getGravite());
        n.setRetourProduit(retour);
        return nonConformiteRepository.save(n);
    }

    @Transactional
    public NonConformite update(Long id, NonConformite details) {
        NonConformite n = nonConformiteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Non-conformité introuvable"));
        n.setDescription(details.getDescription());
        n.setGravite(details.getGravite());
        return nonConformiteRepository.save(n);
    }

    @Transactional
    public void delete(Long id) {
        nonConformiteRepository.deleteById(id);
    }

    public List<NonConformite> byRetour(Long retourId, UserPrincipal user) {
        RetourProduit retour = retourProduitRepository.findById(retourId)
                .orElseThrow(() -> new IllegalArgumentException("Retour introuvable"));
        if (user.isClient()) {
            if (retour.getUtilisateur() == null || !user.id().equals(retour.getUtilisateur().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }
        return nonConformiteRepository.findByRetourProduitId(retourId);
    }

    private boolean canClientSee(NonConformite n, UserPrincipal user) {
        return n.getRetourProduit() != null
                && n.getRetourProduit().getUtilisateur() != null
                && user.id().equals(n.getRetourProduit().getUtilisateur().getId());
    }
}
