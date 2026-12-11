package com.reservas.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record RequisicaoReserva(
    @NotNull Long recursoId,
    @NotNull Long usuarioId,
    @NotNull @Future LocalDateTime dataInicio,
    @NotNull LocalDateTime dataFim,
    @Size(max = 255) String observacao
) {
    @AssertTrue(message = "dataFim deve ser depois de dataInicio")
    public boolean isPeriodoValido() {
        return dataInicio == null || dataFim == null || dataFim.isAfter(dataInicio);
    }
}