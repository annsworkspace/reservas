package com.reservas.backend.excecao;

// 400: a requisição está bem formada, mas viola uma regra de negócio (ex.: recurso inativo)
public class ExcecaoRegraNegocio extends RuntimeException {
    public ExcecaoRegraNegocio(String mensagem) {
        super(mensagem);
    }
}
