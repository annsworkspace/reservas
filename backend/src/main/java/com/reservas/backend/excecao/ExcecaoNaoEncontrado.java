package com.reservas.backend.excecao;

// 404: o ID informado não existe
public class ExcecaoNaoEncontrado extends RuntimeException {
    public ExcecaoNaoEncontrado(String mensagem) {
        super(mensagem);
    }
}
