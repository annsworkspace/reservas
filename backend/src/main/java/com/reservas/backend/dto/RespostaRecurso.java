package com.reservas.backend.dto;

import com.reservas.backend.entidade.TipoRecurso;

public record RespostaRecurso(Long id, String nome, TipoRecurso tipo, Integer capacidade, boolean ativo) {}
