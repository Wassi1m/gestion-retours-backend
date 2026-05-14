package com.gestion.retours.controller;

import com.gestion.retours.annotation.LoggedApi;
import com.gestion.retours.dto.RetourTraitementRequest;
import com.gestion.retours.entity.RetourProduit;
import com.gestion.retours.security.UserPrincipal;
import com.gestion.retours.service.RetourProduitService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@LoggedApi("Retours")
@RequestMapping("/api/retours")
public class RetourProduitController {

    private final RetourProduitService retourProduitService;

    public RetourProduitController(RetourProduitService retourProduitService) {
        this.retourProduitService = retourProduitService;
    }

    @GetMapping
    public ResponseEntity<List<RetourProduit>> getAllRetours(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(retourProduitService.getAllRetours(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RetourProduit> getRetourById(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            return retourProduitService.getRetourById(id, user)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }

    @PostMapping
    public ResponseEntity<RetourProduit> createRetour(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestBody RetourProduit retour) {
        return ResponseEntity.ok(retourProduitService.createRetour(retour, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RetourProduit> updateRetour(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @RequestBody RetourProduit retourDetails) {
        try {
            return ResponseEntity.ok(retourProduitService.updateRetour(id, retourDetails, user));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/traiter")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<RetourProduit> traiterRetour(
            @PathVariable Long id,
            @Valid @RequestBody RetourTraitementRequest request) {
        try {
            return ResponseEntity.ok(retourProduitService.traiterParQualite(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRetour(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        try {
            retourProduitService.deleteRetour(id, user);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/etat/{etat}")
    public ResponseEntity<List<RetourProduit>> getRetoursByEtat(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String etat) {
        return ResponseEntity.ok(retourProduitService.getRetoursByEtat(etat, user));
    }

    @GetMapping("/client/{client}")
    public ResponseEntity<List<RetourProduit>> getRetoursByClient(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable String client) {
        return ResponseEntity.ok(retourProduitService.getRetoursByClient(client, user));
    }
}
