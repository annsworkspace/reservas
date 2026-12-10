package com.reservas.backend.dto;

import com.reservas.backend.entity.StatusReserva;
import java.time.LocalDateTime;

public record ReservaResponse(
    Long id,
    Long recursoId,
    String recursoNome,
    String responsavel,
    LocalDateTime inicio,
    LocalDateTime fim,
    StatusReserva status
) {}
