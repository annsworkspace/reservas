package com.reservas.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.reservas.backend.dto.RecursoRequest;
import com.reservas.backend.dto.RecursoResponse;
import com.reservas.backend.dto.ReservaRequest;
import com.reservas.backend.dto.ReservaResponse;
import com.reservas.backend.entity.StatusReserva;
import com.reservas.backend.entity.TipoRecurso;
import com.reservas.backend.entity.Usuario;
import com.reservas.backend.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class FiltrosTest {

    @Autowired private ReservaService reservaService;
    @Autowired private RecursoService recursoService;
    @Autowired private UsuarioRepository usuarioRepository;

    private Long sala, projetor, usuario;
    private final LocalDate amanha = LocalDate.now().plusDays(1);
    private final LocalDate depois = LocalDate.now().plusDays(2);

    @BeforeEach
    void criarDados() {
        sala = recursoService.create(new RecursoRequest("Sala A", TipoRecurso.SALA, 8)).id();
        projetor = recursoService.create(new RecursoRequest("Projetor", TipoRecurso.EQUIPAMENTO, null)).id();
        Long inativa = recursoService.create(new RecursoRequest("Sala Velha", TipoRecurso.SALA, 4)).id();
        recursoService.desativar(inativa);
        usuario = usuarioRepository.save(new Usuario("Ana", "ana.f@empresa.com", "TI")).getId();
    }

    private ReservaResponse reservar(Long recurso, LocalDateTime inicio, LocalDateTime fim) {
        return reservaService.create(new ReservaRequest(recurso, usuario, inicio, fim, null));
    }

    @Test
    void filtraRecursosPorTipoEAtivo() {
        List<String> salasAtivas = recursoService.findAll(TipoRecurso.SALA, false)
            .stream().map(RecursoResponse::nome).toList();

        assertEquals(List.of("Sala A"), salasAtivas);                          // inactive hidden
        assertEquals(2, recursoService.findAll(TipoRecurso.SALA, true).size()); // includes inactive
        assertEquals(2, recursoService.findAll(null, false).size());            // all active, any type
    }

    @Test
    void filtraReservasPorDataStatusERecurso() {
        reservar(sala, amanha.atTime(9, 0), amanha.atTime(10, 0));
        ReservaResponse noite = reservar(projetor, amanha.atTime(23, 0), depois.atTime(1, 0)); // crosses midnight
        reservar(sala, depois.atTime(14, 0), depois.atTime(15, 0));
        reservaService.cancelar(noite.id());

        assertEquals(2, reservaService.findAll(amanha, null, null).size());   // 9h + the night one
        assertEquals(2, reservaService.findAll(depois, null, null).size());   // the night one + 14h
        assertEquals(1, reservaService.findAll(depois, StatusReserva.CONFIRMADA, null).size());
        assertEquals(1, reservaService.findAll(null, StatusReserva.CANCELADA, null).size());
        assertEquals(2, reservaService.findAll(null, null, sala).size());
        assertEquals(3, reservaService.findAll(null, null, null).size());     // no filter = all

        // Sorted by dataInicio
        assertEquals(amanha.atTime(9, 0), reservaService.findAll(null, null, null).get(0).dataInicio());
    }
}