package com.reservas.backend.dto;

import com.reservas.backend.entidade.TipoRecurso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RequisicaoRecurso(
    @NotBlank @Size(max = 100) String nome,
    @NotNull TipoRecurso tipo,
    @Positive Integer capacidade
) {
    // Remove espaços nas pontas: " Sala A " e "Sala A" são o mesmo nome
    public RequisicaoRecurso {
        nome = nome == null ? null : nome.strip();
    }
}
