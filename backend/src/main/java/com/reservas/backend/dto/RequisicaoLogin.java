package com.reservas.backend.dto;

import jakarta.validation.constraints.NotBlank;

// Corpo do POST /api/autenticacao/entrar
public record RequisicaoLogin(
    @NotBlank String email,
    @NotBlank String senha
) {
    public RequisicaoLogin {
        email = email == null ? null : email.strip().toLowerCase();
    }
}