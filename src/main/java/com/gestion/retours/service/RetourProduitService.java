package com.gestion.retours.service;

import com.gestion.retours.dto.RetourTraitementRequest;
import com.gestion.retours.entity.HistoriqueRetour;
import com.gestion.retours.entity.RetourProduit;
import com.gestion.retours.entity.Utilisateur;
import com.gestion.retours.repository.HistoriqueRetourRepository;
import com.gestion.retours.repository.RetourProduitRepository;
import com.gestion.retours.repository.UtilisateurRepository;
import com.gestion.retours.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class RetourProduitService {

    private final RetourProduitRepository retourProduitRepository;
    private final HistoriqueRetourRepository historiqueRetourRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StockService stockService;

    public RetourProduitService(RetourProduitRepository retourProduitRepository,
                                HistoriqueRetourRepository historiqueRetourRepository,
                                UtilisateurRepository utilisateurRepository,
                                StockService stockService) {
        this.retourProduitRepository = retourProduitRepository;
        this.historiqueRetourRepository = historiqueRetourRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stockService = stockService;
    }

    public List<RetourProduit> getAllRetours(UserPrincipal user) {
        if (user.isClient()) {
            return retourProduitRepository.findByUtilisateur_IdOrderByDateRetourDesc(user.id());
        }
        return retourProduitRepository.findAll();
    }

    public Optional<RetourProduit> getRetourById(Long id, UserPrincipal user) {
        Optional<RetourProduit> opt = retourProduitRepository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        RetourProduit r = opt.get();
        if (user.isClient() && !owns(user, r)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé à ce retour");
        }
        return opt;
    }

    @Transactional
    public RetourProduit createRetour(RetourProduit retour, UserPrincipal user) {
        if (user.isClient()) {
            Utilisateur u = utilisateurRepository.findById(user.id())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
            retour.setUtilisateur(u);
            retour.setEtatTraitement("EN_ATTENTE");
        } else if (retour.getUtilisateur() != null && retour.getUtilisateur().getId() != null) {
            retour.setUtilisateur(utilisateurRepository.findById(retour.getUtilisateur().getId()).orElse(null));
        }
        RetourProduit saved = retourProduitRepository.save(retour);
        enregistrerHistorique(saved,
                "Déclaration enregistrée",
                resolveDeclarant(saved));
        return saved;
    }

    @Transactional
    public RetourProduit updateRetour(Long id, RetourProduit retourDetails, UserPrincipal user) {
        RetourProduit retour = retourProduitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Retour non trouvé"));
        if (user.isClient() && !owns(user, retour)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String etatAvant = retour.getEtatTraitement();
        retour.setProduit(retourDetails.getProduit());
        retour.setClient(retourDetails.getClient());
        retour.setRaison(retourDetails.getRaison());
        if (user.isClient()) {
            retour.setEtatTraitement(etatAvant);
            if (retour.getUtilisateur() == null) {
                retour.setUtilisateur(utilisateurRepository.findById(user.id()).orElseThrow());
            }
        } else {
            retour.setEtatTraitement(retourDetails.getEtatTraitement());
            retour.setUtilisateur(retourDetails.getUtilisateur());
        }
        RetourProduit saved = retourProduitRepository.save(retour);
        Utilisateur actor = user.isClient()
                ? utilisateurRepository.findById(user.id()).orElseGet(this::resolveQualiteDefault)
                : resolveQualiteDefault();
        appliquerEffetsChangementEtat(saved, etatAvant, saved.getEtatTraitement(), actor);
        return saved;
    }

    @Transactional
    public RetourProduit traiterParQualite(Long id, RetourTraitementRequest req) {
        RetourProduit retour = retourProduitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Retour non trouvé"));
        String etatAvant = retour.getEtatTraitement();
        retour.setEtatTraitement(req.getEtatTraitement());
        RetourProduit saved = retourProduitRepository.save(retour);
        Utilisateur employe = req.getEmployeId() != null
                ? utilisateurRepository.findById(req.getEmployeId()).orElseGet(this::resolveQualiteDefault)
                : resolveQualiteDefault();
        appliquerEffetsChangementEtat(saved, etatAvant, saved.getEtatTraitement(), employe);
        return saved;
    }

    @Transactional
    public void deleteRetour(Long id, UserPrincipal user) {
        RetourProduit r = retourProduitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Retour non trouvé"));
        if (user.isClient() && !owns(user, r)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        retourProduitRepository.deleteById(id);
    }

    public List<RetourProduit> getRetoursByEtat(String etat, UserPrincipal user) {
        if (user.isClient()) {
            return retourProduitRepository.findByUtilisateur_IdOrderByDateRetourDesc(user.id()).stream()
                    .filter(x -> etat.equalsIgnoreCase(x.getEtatTraitement()))
                    .toList();
        }
        return retourProduitRepository.findByEtatTraitement(etat);
    }

    public List<RetourProduit> getRetoursByClient(String client, UserPrincipal user) {
        if (user.isClient()) {
            return retourProduitRepository.findByUtilisateur_IdOrderByDateRetourDesc(user.id()).stream()
                    .filter(x -> client.equalsIgnoreCase(x.getClient()))
                    .toList();
        }
        return retourProduitRepository.findByClient(client);
    }

    private boolean owns(UserPrincipal user, RetourProduit r) {
        return r.getUtilisateur() != null && user.id().equals(r.getUtilisateur().getId());
    }

    private void appliquerEffetsChangementEtat(RetourProduit entity, String etatAvant, String etatApres, Utilisateur employe) {
        if (etatApres == null || etatApres.equals(etatAvant)) {
            return;
        }
        enregistrerHistorique(entity,
                "Changement d'état : " + etatAvant + " → " + etatApres,
                employe);
        if ("RESOLU".equalsIgnoreCase(etatApres) && !"RESOLU".equalsIgnoreCase(etatAvant)) {
            stockService.incrementerPourProduit(entity.getProduit(), 1);
        }
    }

    private void enregistrerHistorique(RetourProduit retour, String action, Utilisateur employe) {
        HistoriqueRetour h = new HistoriqueRetour();
        h.setRetourProduit(retour);
        h.setRetour("Retour #" + retour.getId() + " — " + retour.getProduit());
        h.setAction(action);
        h.setEmploye(employe);
        historiqueRetourRepository.save(h);
    }

    private Utilisateur resolveQualiteDefault() {
        return utilisateurRepository.findFirstByRoleOrderByIdAsc("QUALITE")
                .or(() -> utilisateurRepository.findFirstByRoleOrderByIdAsc("ADMIN"))
                .orElseThrow(() -> new IllegalStateException("Aucun utilisateur QUALITE ou ADMIN en base"));
    }

    private Utilisateur resolveDeclarant(RetourProduit retour) {
        if (retour.getUtilisateur() != null && retour.getUtilisateur().getId() != null) {
            return utilisateurRepository.findById(retour.getUtilisateur().getId())
                    .orElseGet(this::resolveQualiteDefault);
        }
        return utilisateurRepository.findFirstByRoleOrderByIdAsc("CLIENT")
                .orElseGet(this::resolveQualiteDefault);
    }
}
