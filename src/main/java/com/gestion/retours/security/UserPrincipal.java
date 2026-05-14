package com.gestion.retours.security;

public record UserPrincipal(Long id, String email, String role) {

    public boolean isClient() {
        return "CLIENT".equalsIgnoreCase(role);
    }

    public boolean isStaff() {
        return "QUALITE".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }
}
