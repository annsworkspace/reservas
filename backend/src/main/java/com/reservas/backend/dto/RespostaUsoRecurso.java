package com.reservas.backend.dto;

import com.reservas.backend.entidade.TipoRecurso;

// Uma linha do ranking mensal
public record RespostaUsoRecurso(Long recursoId, String recursoNome, TipoRecurso tipo, Long totalReservas) {}
