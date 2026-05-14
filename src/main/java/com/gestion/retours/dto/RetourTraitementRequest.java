package com.gestion.retours.dto;

import jakarta.validation.constraints.NotBlank;

public class RetourTraitementRequest {

    @NotBlank
    private String etatTraitement;

    /** Utilisateur qualité / admin ayant effectué l'action (optionnel : sinon 1er compte QUALITE) */
    private Long employeId;

    public String getEtatTraitement() {
        return etatTraitement;
    }

    public void setEtatTraitement(String etatTraitement) {
        this.etatTraitement = etatTraitement;
    }

    public Long getEmployeId() {
        return employeId;
    }

    public void setEmployeId(Long employeId) {
        this.employeId = employeId;
    }
}
