package com.reservas.backend.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// Plain unit test: no Spring, no database. Runs in milliseconds.
class ReservaRequestValidationTest {

    private static Validator validator;

    private final LocalDateTime amanha = LocalDateTime.now().plusDays(1)
        .withHour(0).withMinute(0).withSecond(0).withNano(0);

    @BeforeAll
    static void criarValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    // Returns the names of the fields that failed validation
    private Set<String> camposComErro(ReservaRequest request) {
        Set<ConstraintViolation<ReservaRequest>> erros = validator.validate(request);
        return erros.stream().map(e -> e.getPropertyPath().toString())
            .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void aceitaRequestValido() {
        ReservaRequest request = new ReservaRequest(1L, "Ana", amanha.withHour(14), amanha.withHour(16));

        assertTrue(camposComErro(request).isEmpty());
    }

    @Test
    void rejeitaFimAntesDoInicio() {
        ReservaRequest request = new ReservaRequest(1L, "Ana", amanha.withHour(16), amanha.withHour(14));

        assertEquals(Set.of("periodoValido"), camposComErro(request));
    }

    @Test
    void rejeitaFimIgualAoInicio() {
        ReservaRequest request = new ReservaRequest(1L, "Ana", amanha.withHour(14), amanha.withHour(14));

        assertEquals(Set.of("periodoValido"), camposComErro(request));
    }

    @Test
    void rejeitaInicioNoPassado() {
        LocalDateTime ontem = LocalDateTime.now().minusDays(1);
        ReservaRequest request = new ReservaRequest(1L, "Ana", ontem, ontem.plusHours(1));

        assertEquals(Set.of("inicio"), camposComErro(request));
    }

    @Test
    void rejeitaCamposObrigatoriosVazios() {
        ReservaRequest request = new ReservaRequest(null, " ", null, null);

        assertEquals(Set.of("recursoId", "responsavel", "inicio", "fim"), camposComErro(request));
    }
}
