package com.reservas.backend.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaUsoRecurso;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.entidade.Usuario;
import com.reservas.backend.excecao.ExcecaoRegraNegocio;
import com.reservas.backend.repositorio.UsuarioRepositorio;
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
class RelatorioServicoTest {

    @Autowired private RelatorioServico relatorioServico;
    @Autowired private ReservaServico reservaServico;
    @Autowired private RecursoServico recursoServico;
    @Autowired private UsuarioRepositorio usuarioRepositorio;

    // Mês que vem: sempre no futuro, então as reservas são válidas
    private final YearMonth mes = YearMonth.now().plusMonths(1);
    private Long salaA, salaB, projetor, usuario;

    @BeforeEach
    void criarDados() {
        salaA = recursoServico.criar(new RequisicaoRecurso("Sala A", TipoRecurso.SALA, 8)).id();
        salaB = recursoServico.criar(new RequisicaoRecurso("Sala B", TipoRecurso.SALA, 4)).id();
        projetor = recursoServico.criar(new RequisicaoRecurso("Projetor", TipoRecurso.EQUIPAMENTO, null)).id();
        usuario = usuarioRepositorio.save(new Usuario("Ana", "ana.r@empresa.com", "TI", "hash-de-teste")).getId();
    }

    private Long reservar(Long recurso, LocalDate dia, int hora) {
        return reservaServico.criar(new RequisicaoReserva(
            recurso, dia.atTime(hora, 0), dia.atTime(hora + 1, 0), null), usuario).id();
    }

    @Test
    void ranqueiaPorQuantidadeDeReservasConfirmadas() {
        reservar(salaB, mes.atDay(5), 9);
        reservar(salaB, mes.atDay(5), 14);
        reservar(salaB, mes.atDay(6), 9);
        reservar(salaA, mes.atDay(5), 9);
        Long cancelada = reservar(projetor, mes.atDay(7), 9);
        reservaServico.cancelar(cancelada, "ana.r@empresa.com"); // cancelada: não conta
        reservar(projetor, mes.plusMonths(1).atDay(1), 9); // outro mês: não conta

        List<RespostaUsoRecurso> ranking = relatorioServico.maisUtilizados(mes.getMonthValue(), mes.getYear());

        assertEquals(List.of("Sala B", "Sala A", "Projetor"),
            ranking.stream().map(RespostaUsoRecurso::recursoNome).toList());
        assertEquals(List.of(3L, 1L, 0L),
            ranking.stream().map(RespostaUsoRecurso::totalReservas).toList());
    }

    @Test
    void recursoSemReservasApareceComZero() {
        List<RespostaUsoRecurso> ranking = relatorioServico.maisUtilizados(mes.getMonthValue(), mes.getYear());

        // LEFT JOIN: os 3 recursos aparecem, com 0, ordenados por nome
        assertEquals(3, ranking.size());
        assertEquals(List.of(0L, 0L, 0L), ranking.stream().map(RespostaUsoRecurso::totalReservas).toList());
        assertEquals("Projetor", ranking.get(0).recursoNome());
    }

    @Test
    void rejeitaMesInvalido() {
        assertThrows(ExcecaoRegraNegocio.class, () -> relatorioServico.maisUtilizados(13, 2026));
        assertThrows(ExcecaoRegraNegocio.class, () -> relatorioServico.maisUtilizados(0, 2026));
    }

    @Test
    void rejeitaAnoInvalido() {
        assertThrows(ExcecaoRegraNegocio.class, () -> relatorioServico.maisUtilizados(1, 1_000_000_000));
    }
}
