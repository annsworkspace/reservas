package com.reservas.backend.servico;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaReserva;
import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.entidade.Usuario;
import com.reservas.backend.excecao.ExcecaoConflito;
import com.reservas.backend.excecao.ExcecaoNaoEncontrado;
import com.reservas.backend.excecao.ExcecaoRegraNegocio;
import com.reservas.backend.repositorio.UsuarioRepositorio;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest   // sobe a aplicação inteira, usando o banco H2 de teste
@Transactional    // cada teste é desfeito no final, então um teste não afeta o outro
class ReservaServicoTest {

    @Autowired
    private ReservaServico reservaServico;

    @Autowired
    private RecursoServico recursoServico;

    // Grava o usuário direto no banco: aqui o foco é a reserva, não o cadastro
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    private Long recursoId;
    private Long usuarioId;

    // Amanhã à meia-noite: sempre no futuro, seja qual for a hora em que os testes rodam
    private final LocalDateTime amanha = LocalDateTime.now().plusDays(1)
        .withHour(0).withMinute(0).withSecond(0).withNano(0);

    @BeforeEach
    void criarDados() {
        recursoId = recursoServico.criar(new RequisicaoRecurso("Sala Teste", TipoRecurso.SALA, 8)).id();
        usuarioId = usuarioRepositorio.save(new Usuario("Ana Teste", "ana.teste@empresa.com", "TI", "hash-de-teste")).getId();
    }

    // Auxiliar: reserva recursoId amanhã, de horaInicio até horaFim
    private RespostaReserva reservar(int horaInicio, int horaFim) {
        return reservaServico.criar(new RequisicaoReserva(
            recursoId, amanha.withHour(horaInicio), amanha.withHour(horaFim), "Reunião de teste"), usuarioId);
    }

    @Test
    void criaReservaQuandoHorarioEstaLivre() {
        RespostaReserva reserva = reservar(14, 16);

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

        ExcecaoConflito erro = assertThrows(ExcecaoConflito.class, () -> reservar(15, 17));
        assertTrue(erro.getMessage().contains("já está reservado"));
    }

    @Test
    void rejeitaReservaDentroDeOutra() {
        reservar(14, 17);

        assertThrows(ExcecaoConflito.class, () -> reservar(15, 16));
    }

    @Test
    void permiteReservasEmSequencia() {
        reservar(14, 16);

        assertDoesNotThrow(() -> reservar(16, 17));
    }

    @Test
    void reservaCanceladaLiberaOHorario() {
        RespostaReserva reserva = reservar(14, 16);
        RespostaReserva cancelada = reservaServico.cancelar(reserva.id(), "ana.teste@empresa.com");

        assertEquals(StatusReserva.CANCELADA, cancelada.status());
        assertDoesNotThrow(() -> reservar(14, 16));
    }

    @Test
    void naoCancelaDuasVezes() {
        RespostaReserva reserva = reservar(14, 16);
        reservaServico.cancelar(reserva.id(), "ana.teste@empresa.com");

        assertThrows(ExcecaoConflito.class, () -> reservaServico.cancelar(reserva.id(), "ana.teste@empresa.com"));
    }

    @Test
    void rejeitaRecursoInativoComErro400() {
        recursoServico.desativar(recursoId);

        // O guia (4.1) diz que recurso inativo é 400, que é o que ExcecaoRegraNegocio produz
        assertThrows(ExcecaoRegraNegocio.class, () -> reservar(14, 16));
    }

    @Test
    void rejeitaRecursoInexistente() {
        RequisicaoReserva requisicao = new RequisicaoReserva(
            999_999L, amanha.withHour(14), amanha.withHour(16), null);

        assertThrows(ExcecaoNaoEncontrado.class, () -> reservaServico.criar(requisicao, usuarioId));
    }

    @Test
    void rejeitaUsuarioInexistente() {
        RequisicaoReserva requisicao = new RequisicaoReserva(
            recursoId, amanha.withHour(14), amanha.withHour(16), null);

        assertThrows(ExcecaoNaoEncontrado.class, () -> reservaServico.criar(requisicao, 999_999L));
    }
}
