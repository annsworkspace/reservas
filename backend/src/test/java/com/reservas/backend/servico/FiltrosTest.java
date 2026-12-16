package com.reservas.backend.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaRecurso;
import com.reservas.backend.dto.RespostaReserva;
import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.entidade.Usuario;
import com.reservas.backend.excecao.ExcecaoConflito;
import com.reservas.backend.repositorio.UsuarioRepositorio;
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

    @Autowired private ReservaServico reservaServico;
    @Autowired private RecursoServico recursoServico;
    @Autowired private UsuarioRepositorio usuarioRepositorio;

    private Long sala, projetor, usuario;
    private final LocalDate amanha = LocalDate.now().plusDays(1);
    private final LocalDate depois = LocalDate.now().plusDays(2);

    @BeforeEach
    void criarDados() {
        sala = recursoServico.criar(new RequisicaoRecurso("Sala A", TipoRecurso.SALA, 8)).id();
        projetor = recursoServico.criar(new RequisicaoRecurso("Projetor", TipoRecurso.EQUIPAMENTO, null)).id();
        Long inativa = recursoServico.criar(new RequisicaoRecurso("Sala Velha", TipoRecurso.SALA, 4)).id();
        recursoServico.desativar(inativa);
        usuario = usuarioRepositorio.save(new Usuario("Ana", "ana.f@empresa.com", "TI", "hash-de-teste")).getId();
    }

    private RespostaReserva reservar(Long recurso, LocalDateTime inicio, LocalDateTime fim) {
        return reservaServico.criar(new RequisicaoReserva(recurso, inicio, fim, null), usuario);
    }

    @Test
    void filtraRecursosPorTipoEAtivo() {
        List<String> salasAtivas = recursoServico.listar(TipoRecurso.SALA, false)
            .stream().map(RespostaRecurso::nome).toList();

        assertEquals(List.of("Sala A"), salasAtivas);                           // inativa escondida
        assertEquals(2, recursoServico.listar(TipoRecurso.SALA, true).size()); // inclui a inativa
        assertEquals(2, recursoServico.listar(null, false).size());            // todos os ativos, qualquer tipo
    }

    @Test
    void nomeDeRecursoNaoDiferenciaMaiusculasNemEspacos() {
        assertThrows(ExcecaoConflito.class,
            () -> recursoServico.criar(new RequisicaoRecurso("  sala a ", TipoRecurso.SALA, 2)));
    }

    @Test
    void filtraReservasPorDataStatusERecurso() {
        reservar(sala, amanha.atTime(9, 0), amanha.atTime(10, 0));
        RespostaReserva noite = reservar(projetor, amanha.atTime(23, 0), depois.atTime(1, 0)); // cruza a meia-noite
        reservar(sala, depois.atTime(14, 0), depois.atTime(15, 0));
        reservaServico.cancelar(noite.id(), "ana.f@empresa.com");

        assertEquals(2, reservaServico.listar(amanha, null, null, null).size());   // 9h + a da noite
        assertEquals(2, reservaServico.listar(depois, null, null, null).size());   // a da noite + 14h
        assertEquals(1, reservaServico.listar(depois, StatusReserva.CONFIRMADA, null, null).size());
        assertEquals(1, reservaServico.listar(null, StatusReserva.CANCELADA, null, null).size());
        assertEquals(2, reservaServico.listar(null, null, sala, null).size());
        assertEquals(3, reservaServico.listar(null, null, null, null).size());     // sem filtro = todas
        assertEquals(2, reservaServico.listar(null, null, null, TipoRecurso.SALA).size());        // as duas da sala
        assertEquals(1, reservaServico.listar(null, null, null, TipoRecurso.EQUIPAMENTO).size()); // a do projetor (cancelada, mas sem filtro de status)

        // Ordenadas por dataInicio
        assertEquals(amanha.atTime(9, 0), reservaServico.listar(null, null, null, null).get(0).dataInicio());
    }
}