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
import com.reservas.backend.entity.Usuario;
import com.reservas.backend.exception.BusinessRuleException;
import com.reservas.backend.exception.ConflictException;
import com.reservas.backend.exception.ResourceNotFoundException;
import com.reservas.backend.repository.UsuarioRepository;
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

    // Users have no API for creating them (they come from seed.sql), so tests save one directly
    @Autowired
    private UsuarioRepository usuarioRepository;

    private Long recursoId;
    private Long usuarioId;

    // Tomorrow at midnight: always in the future, whatever time the tests run
    private final LocalDateTime amanha = LocalDateTime.now().plusDays(1)
        .withHour(0).withMinute(0).withSecond(0).withNano(0);

    @BeforeEach
    void criarDados() {
        recursoId = recursoService.create(new RecursoRequest("Sala Teste", TipoRecurso.SALA, 8)).id();
        usuarioId = usuarioRepository.save(new Usuario("Ana Teste", "ana.teste@empresa.com", "TI")).getId();
    }

    // Helper: books recursoId tomorrow, from horaInicio to horaFim
    private ReservaResponse reservar(int horaInicio, int horaFim) {
        return reservaService.create(new ReservaRequest(
            recursoId, usuarioId, amanha.withHour(horaInicio), amanha.withHour(horaFim), "Reunião de teste"));
    }

    @Test
    void criaReservaQuandoHorarioEstaLivre() {
        ReservaResponse reserva = reservar(14, 16);

        assertNotNull(reserva.id());
        assertEquals(StatusReserva.CONFIRMADA, reserva.status());
        assertEquals("Sala Teste", reserva.recursoNome());
        assertEquals(TipoRecurso.SALA, reserva.recursoTipo());
        assertEquals("Ana Teste", reserva.usuarioNome());
        assertEquals("TI", reserva.usuarioDepartamento());
        assertEquals("Reunião de teste", reserva.observacao());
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
        ReservaResponse cancelada = reservaService.cancelar(reserva.id());

        assertEquals(StatusReserva.CANCELADA, cancelada.status());
        assertDoesNotThrow(() -> reservar(14, 16));
    }

    @Test
    void naoCancelaDuasVezes() {
        ReservaResponse reserva = reservar(14, 16);
        reservaService.cancelar(reserva.id());

        assertThrows(ConflictException.class, () -> reservaService.cancelar(reserva.id()));
    }

    @Test
    void rejeitaRecursoInativoComErro400() {
        recursoService.desativar(recursoId);

        // The guide (4.1) says an inactive recurso is a 400, which BusinessRuleException maps to
        assertThrows(BusinessRuleException.class, () -> reservar(14, 16));
    }

    @Test
    void rejeitaRecursoInexistente() {
        ReservaRequest request = new ReservaRequest(
            999_999L, usuarioId, amanha.withHour(14), amanha.withHour(16), null);

        assertThrows(ResourceNotFoundException.class, () -> reservaService.create(request));
    }

    @Test
    void rejeitaUsuarioInexistente() {
        ReservaRequest request = new ReservaRequest(
            recursoId, 999_999L, amanha.withHour(14), amanha.withHour(16), null);

        assertThrows(ResourceNotFoundException.class, () -> reservaService.create(request));
    }
}
