package com.reservas.backend.excecao;

// 409: conflita com o estado atual (nome duplicado, horário já reservado, reserva já cancelada)
public class ExcecaoConflito extends RuntimeException {
    public ExcecaoConflito(String mensagem) {
        super(mensagem);
    }
}
