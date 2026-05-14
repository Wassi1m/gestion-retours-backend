package com.gestion.retours.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class NonConformiteCreateRequest {

    @NotNull
    private Long retourProduitId;

    @NotBlank
    private String description;

    @NotBlank
    private String gravite;

    public Long getRetourProduitId() {
        return retourProduitId;
    }

    public void setRetourProduitId(Long retourProduitId) {
        this.retourProduitId = retourProduitId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGravite() {
        return gravite;
    }

    public void setGravite(String gravite) {
        this.gravite = gravite;
    }
}
