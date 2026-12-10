package com.reservas.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ReservaRequest(
    @NotNull Long recursoId,
    @NotBlank @Size(max = 100) String responsavel,
    @NotNull @Future LocalDateTime inicio,
    @NotNull LocalDateTime fim
) {
    // Validation that compares two fields: shows up as the error field "periodoValido"
    @AssertTrue(message = "fim deve ser depois de inicio")
    public boolean isPeriodoValido() {
        return inicio == null || fim == null || fim.isAfter(inicio);
    }
}