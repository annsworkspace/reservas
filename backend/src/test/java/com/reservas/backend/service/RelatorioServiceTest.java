package com.reservas.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.reservas.backend.dto.RecursoRequest;
import com.reservas.backend.dto.ReservaRequest;
import com.reservas.backend.dto.UsoRecursoResponse;
import com.reservas.backend.entity.TipoRecurso;
import com.reservas.backend.entity.Usuario;
import com.reservas.backend.exception.BusinessRuleException;
import com.reservas.backend.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class RelatorioServiceTest {

    @Autowired private RelatorioService relatorioService;
    @Autowired private ReservaService reservaService;
    @Autowired private RecursoService recursoService;
    @Autowired private UsuarioRepository usuarioRepository;

    // Next month: always in the future, so the bookings are valid
    private final YearMonth mes = YearMonth.now().plusMonths(1);
    private Long salaA, salaB, projetor, usuario;

    @BeforeEach
    void criarDados() {
        salaA = recursoService.create(new RecursoRequest("Sala A", TipoRecurso.SALA, 8)).id();
        salaB = recursoService.create(new RecursoRequest("Sala B", TipoRecurso.SALA, 4)).id();
        projetor = recursoService.create(new RecursoRequest("Projetor", TipoRecurso.EQUIPAMENTO, null)).id();
        usuario = usuarioRepository.save(new Usuario("Ana", "ana.r@empresa.com", "TI")).getId();
    }

    private Long reservar(Long recurso, LocalDate dia, int hora) {
        return reservaService.create(new ReservaRequest(
            recurso, usuario, dia.atTime(hora, 0), dia.atTime(hora + 1, 0), null)).id();
    }

    @Test
    void rankeiaPorQuantidadeDeReservasConfirmadas() {
        reservar(salaB, mes.atDay(5), 9);
        reservar(salaB, mes.atDay(5), 14);
        reservar(salaB, mes.atDay(6), 9);
        reservar(salaA, mes.atDay(5), 9);
        Long cancelada = reservar(projetor, mes.atDay(7), 9);
        reservaService.cancelar(cancelada);                // cancelled: doesn't count
        reservar(projetor, mes.plusMonths(1).atDay(1), 9); // other month: doesn't count

        List<UsoRecursoResponse> ranking = relatorioService.maisUtilizados(mes.getMonthValue(), mes.getYear());

        assertEquals(List.of("Sala B", "Sala A", "Projetor"),
            ranking.stream().map(UsoRecursoResponse::recursoNome).toList());
        assertEquals(List.of(3L, 1L, 0L),
            ranking.stream().map(UsoRecursoResponse::totalReservas).toList());
    }

    @Test
    void recursoSemReservasApareceComZero() {
        List<UsoRecursoResponse> ranking = relatorioService.maisUtilizados(mes.getMonthValue(), mes.getYear());

        // LEFT JOIN: all 3 recursos appear, with 0, sorted by name
        assertEquals(3, ranking.size());
        assertEquals(List.of(0L, 0L, 0L), ranking.stream().map(UsoRecursoResponse::totalReservas).toList());
        assertEquals("Projetor", ranking.get(0).recursoNome());
    }

    @Test
    void rejeitaMesInvalido() {
        assertThrows(BusinessRuleException.class, () -> relatorioService.maisUtilizados(13, 2026));
    }
}