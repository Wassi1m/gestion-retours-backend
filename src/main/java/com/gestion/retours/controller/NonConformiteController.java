package com.gestion.retours.controller;

import com.gestion.retours.annotation.LoggedApi;
import com.gestion.retours.dto.NonConformiteCreateRequest;
import com.gestion.retours.entity.NonConformite;
import com.gestion.retours.security.UserPrincipal;
import com.gestion.retours.service.NonConformiteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@LoggedApi("NonConformites")
@RequestMapping("/api/non-conformites")
public class NonConformiteController {

    private final NonConformiteService nonConformiteService;

    public NonConformiteController(NonConformiteService nonConformiteService) {
        this.nonConformiteService = nonConformiteService;
    }

    @GetMapping
    public ResponseEntity<List<NonConformite>> getAllNonConformites(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(nonConformiteService.findAll(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NonConformite> getNonConformiteById(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        return nonConformiteService.findById(id, user)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<NonConformite> createNonConformite(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody NonConformiteCreateRequest request) {
        try {
            return ResponseEntity.ok(nonConformiteService.create(request, user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<NonConformite> updateNonConformite(@PathVariable Long id, @RequestBody NonConformite nonConformiteDetails) {
        try {
            return ResponseEntity.ok(nonConformiteService.update(id, nonConformiteDetails));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUALITE','ADMIN')")
    public ResponseEntity<Void> deleteNonConformite(@PathVariable Long id) {
        nonConformiteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/retour/{retourId}")
    public ResponseEntity<List<NonConformite>> getNonConformitesByRetour(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long retourId) {
        try {
            return ResponseEntity.ok(nonConformiteService.byRetour(retourId, user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
