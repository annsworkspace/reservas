package com.reservas.backend.excecao;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class TratadorGlobalExcecoes {

    // 404: o ID não existe
    @ExceptionHandler(ExcecaoNaoEncontrado.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(ExcecaoNaoEncontrado excecao) {
        return erro(HttpStatus.NOT_FOUND, excecao.getMessage());
    }

    // 400: o @Valid falhou (nome em branco, capacidade negativa, datas invertidas etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalido(MethodArgumentNotValidException excecao) {
        Map<String, String> erros = new LinkedHashMap<>();
        excecao.getBindingResult().getFieldErrors()
            .forEach(e -> erros.putIfAbsent(e.getField(), e.getDefaultMessage()));
        excecao.getBindingResult().getGlobalErrors()
            .forEach(e -> erros.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(erros);
    }

    // 400: JSON quebrado, ou texto onde deveria haver número/data ("recursoId": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> corpoIlegivel(HttpMessageNotReadableException excecao) {
        return erro(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido");
    }

    // 400: tipo errado na URL, ex.: /api/reservas/abc ou ?status=XYZ
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tipoInvalido(MethodArgumentTypeMismatchException excecao) {
        return erro(HttpStatus.BAD_REQUEST, "Valor inválido para '" + excecao.getName() + "'");
    }

    // 409: conflita com o estado atual (nome duplicado, horário já reservado)
    @ExceptionHandler(ExcecaoConflito.class)
    public ResponseEntity<Map<String, String>> conflito(ExcecaoConflito excecao) {
        return erro(HttpStatus.CONFLICT, excecao.getMessage());
    }

    // 409: o banco recusou a gravação (ex.: duas requisições simultâneas com o mesmo nome)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridade(DataIntegrityViolationException excecao) {
        return erro(HttpStatus.CONFLICT, "Os dados conflitam com um registro existente");
    }

    // 400: viola uma regra de negócio (ex.: reservar um recurso inativo)
    @ExceptionHandler(ExcecaoRegraNegocio.class)
    public ResponseEntity<Map<String, String>> regraNegocio(ExcecaoRegraNegocio excecao) {
        return erro(HttpStatus.BAD_REQUEST, excecao.getMessage());
    }

    // 401: e-mail ou senha errados no POST /api/autenticacao/entrar
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, String>> naoAutenticado(AuthenticationException excecao) {
        return erro(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
    }

        // 403: tentou cancelar a reserva de outra pessoa sem ser administrador
    @ExceptionHandler(ExcecaoProibido.class)
    public ResponseEntity<Map<String, String>> proibido(ExcecaoProibido excecao) {
        return erro(HttpStatus.FORBIDDEN, excecao.getMessage());
    }

    private ResponseEntity<Map<String, String>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}