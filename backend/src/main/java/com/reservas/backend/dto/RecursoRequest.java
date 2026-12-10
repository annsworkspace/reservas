package com.reservas.backend.dto;

import com.reservas.backend.entity.TipoRecurso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RecursoRequest(
    @NotBlank @Size(max = 100) String nome,
    @NotNull TipoRecurso tipo,
    @Positive Integer capacidade
) {}
