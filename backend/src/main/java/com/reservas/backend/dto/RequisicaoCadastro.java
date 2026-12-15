package com.reservas.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Corpo do POST /api/autenticacao/cadastro ("Criar conta")
public record RequisicaoCadastro(
    @NotBlank @Size(max = 100) String nome,
    @NotBlank @Email @Size(max = 120) String email,
    @NotBlank @Size(max = 80) String departamento,
    @NotBlank @Size(min = 8, max = 72, message = "a senha deve ter entre 8 e 72 caracteres") String senha
) {
    // " Ana@Empresa.com " e "ana@empresa.com" são o mesmo e-mail
    public RequisicaoCadastro {
        nome = nome == null ? null : nome.strip();
        email = email == null ? null : email.strip().toLowerCase();
        departamento = departamento == null ? null : departamento.strip();
    }
}