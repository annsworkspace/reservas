package com.reservas.backend.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reservas.backend.dto.RecursoRequest;
import com.reservas.backend.dto.ReservaRequest;
import com.reservas.backend.dto.ReservaResponse;
import com.reservas.backend.entity.StatusReserva;
import com.reservas.backend.entity.TipoRecurso;
import com.reservas.backend.exception.ConflictException;
import com.reservas.backend.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest   // starts the whole app, using the H2 test database
@Transactional    // each test is rolled back at the end, so tests don't affect each other
class ReservaServiceTest {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private RecursoService recursoService;

    private Long recursoId;

    // Tomorrow at midnight: always in the future, whatever time the tests run
    private final LocalDateTime amanha = LocalDateTime.now().plusDays(1)
        .withHour(0).withMinute(0).withSecond(0).withNano(0);

    @BeforeEach
    void criarRecurso() {
        recursoId = recursoService.create(new RecursoRequest("Sala Teste", TipoRecurso.SALA, null)).id();
    }

    // Helper: books recursoId tomorrow, from horaInicio to horaFim
    private ReservaResponse reservar(int horaInicio, int horaFim) {
        return reservaService.create(new ReservaRequest(
            recursoId, "Ana", amanha.withHour(horaInicio), amanha.withHour(horaFim)));
    }

    @Test
    void criaReservaQuandoHorarioEstaLivre() {
        ReservaResponse reserva = reservar(14, 16);

        assertNotNull(reserva.id());
        assertEquals(StatusReserva.ATIVA, reserva.status());
        assertEquals("Sala Teste", reserva.recursoNome());
    }

    @Test
    void rejeitaReservaSobreposta() {
        reservar(14, 16);

        ConflictException erro = assertThrows(ConflictException.class, () -> reservar(15, 17));
        assertTrue(erro.getMessage().contains("já está reservado"));
    }

    @Test
    void rejeitaReservaDentroDeOutra() {
        reservar(14, 17);

        assertThrows(ConflictException.class, () -> reservar(15, 16));
    }

    @Test
    void permiteReservasEmSequencia() {
        reservar(14, 16);

        assertDoesNotThrow(() -> reservar(16, 17));
    }

    @Test
    void reservaCanceladaLiberaOHorario() {
        ReservaResponse reserva = reservar(14, 16);
        reservaService.cancelar(reserva.id());

        assertDoesNotThrow(() -> reservar(14, 16));
    }

    @Test
    void naoCancelaDuasVezes() {
        ReservaResponse reserva = reservar(14, 16);
        reservaService.cancelar(reserva.id());

        assertThrows(ConflictException.class, () -> reservaService.cancelar(reserva.id()));
    }

    @Test
    void rejeitaRecursoInativo() {
        recursoService.desativar(recursoId);

        assertThrows(ConflictException.class, () -> reservar(14, 16));
    }

    @Test
    void rejeitaRecursoInexistente() {
        ReservaRequest request = new ReservaRequest(
            999_999L, "Ana", amanha.withHour(14), amanha.withHour(16));

        assertThrows(ResourceNotFoundException.class, () -> reservaService.create(request));
    }
}
