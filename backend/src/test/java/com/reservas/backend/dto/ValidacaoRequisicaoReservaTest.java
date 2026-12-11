package com.reservas.backend.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// Teste unitário puro: sem Spring, sem banco. Roda em milissegundos.
class ValidacaoRequisicaoReservaTest {

    private static Validator validador;

    private final LocalDateTime amanha = LocalDateTime.now().plusDays(1)
        .withHour(0).withMinute(0).withSecond(0).withNano(0);

    @BeforeAll
    static void criarValidador() {
        validador = Validation.buildDefaultValidatorFactory().getValidator();
    }

    // Devolve os nomes dos campos que falharam na validação
    private Set<String> camposComErro(RequisicaoReserva requisicao) {
        Set<ConstraintViolation<RequisicaoReserva>> erros = validador.validate(requisicao);
        return erros.stream().map(e -> e.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    @Test
    void aceitaRequisicaoValida() {
        RequisicaoReserva requisicao = new RequisicaoReserva(1L, 1L, amanha.withHour(14), amanha.withHour(16), "Reunião");

        assertTrue(camposComErro(requisicao).isEmpty());
    }

    @Test
    void aceitaSemObservacao() {
        RequisicaoReserva requisicao = new RequisicaoReserva(1L, 1L, amanha.withHour(14), amanha.withHour(16), null);

        assertTrue(camposComErro(requisicao).isEmpty());
    }

    @Test
    void rejeitaDataFimAntesDaDataInicio() {
        RequisicaoReserva requisicao = new RequisicaoReserva(1L, 1L, amanha.withHour(16), amanha.withHour(14), null);

        assertEquals(Set.of("periodoValido"), camposComErro(requisicao));
    }

    @Test
    void rejeitaDataFimIgualADataInicio() {
        RequisicaoReserva requisicao = new RequisicaoReserva(1L, 1L, amanha.withHour(14), amanha.withHour(14), null);

        assertEquals(Set.of("periodoValido"), camposComErro(requisicao));
    }

    @Test
    void rejeitaDataInicioNoPassado() {
        LocalDateTime ontem = LocalDateTime.now().minusDays(1);
        RequisicaoReserva requisicao = new RequisicaoReserva(1L, 1L, ontem, ontem.plusHours(1), null);

        assertEquals(Set.of("dataInicio"), camposComErro(requisicao));
    }

    @Test
    void rejeitaObservacaoLongaDemais() {
        RequisicaoReserva requisicao = new RequisicaoReserva(
            1L, 1L, amanha.withHour(14), amanha.withHour(16), "x".repeat(256));

        assertEquals(Set.of("observacao"), camposComErro(requisicao));
    }

    @Test
    void rejeitaCamposObrigatoriosVazios() {
        RequisicaoReserva requisicao = new RequisicaoReserva(null, null, null, null, null);

        assertEquals(Set.of("recursoId", "usuarioId", "dataInicio", "dataFim"), camposComErro(requisicao));
    }
}
