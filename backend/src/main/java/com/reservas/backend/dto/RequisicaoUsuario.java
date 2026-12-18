package com.reservas.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Corpo do PUT /api/usuarios/{id}: o que o administrador pode mudar em um usuário
public record RequisicaoUsuario(
    @NotBlank @Size(max = 100) String nome,
    @NotBlank @Email @Size(max = 120) String email,
    @NotBlank @Size(max = 80) String departamento,
    boolean administrador
) {
    // Mesma limpeza do cadastro: espaços nas pontas e e-mail em minúsculas
    public RequisicaoUsuario {
        nome = nome == null ? null : nome.strip();
        email = email == null ? null : email.strip().toLowerCase();
        departamento = departamento == null ? null : departamento.strip();
    }
}