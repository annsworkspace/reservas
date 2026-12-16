package com.reservas.backend.excecao;

// 403: está logado, mas não tem permissão para fazer isso
public class ExcecaoProibido extends RuntimeException {
    public ExcecaoProibido(String mensagem) {
        super(mensagem);
    }
}