package com.reservas.backend.dto;

import com.reservas.backend.entity.StatusReserva;
import com.reservas.backend.entity.TipoRecurso;
import java.time.LocalDateTime;

public record ReservaResponse(
    Long id,
    Long recursoId,
    String recursoNome,
    TipoRecurso recursoTipo,
    Long usuarioId,
    String usuarioNome,
    String usuarioDepartamento,
    LocalDateTime dataInicio,
    LocalDateTime dataFim,
    String observacao,
    StatusReserva status
) {}