package com.reservas.backend.dto;

import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.entidade.TipoRecurso;
import java.time.LocalDateTime;

public record RespostaReserva(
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
