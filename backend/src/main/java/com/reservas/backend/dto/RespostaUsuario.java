package com.reservas.backend.dto;

public record RespostaUsuario(Long id, String nome, String email, String departamento, boolean administrador) {}