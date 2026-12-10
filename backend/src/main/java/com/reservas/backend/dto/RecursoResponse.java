package com.reservas.backend.dto;

import com.reservas.backend.entity.TipoRecurso;

public record RecursoResponse(Long id, String nome, TipoRecurso tipo, Integer capacidade, boolean ativo) {}
