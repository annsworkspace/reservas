package com.reservas.backend.dto;

import com.reservas.backend.entity.TipoRecurso;

// One line of the monthly ranking
public record UsoRecursoResponse(Long recursoId, String recursoNome, TipoRecurso tipo, Long totalReservas) {}
