package com.reservas.backend.servico;

import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaReserva;
import com.reservas.backend.entidade.Recurso;
import com.reservas.backend.entidade.Reserva;
import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.entidade.Usuario;
import com.reservas.backend.excecao.ExcecaoConflito;
import com.reservas.backend.excecao.ExcecaoNaoEncontrado;
import com.reservas.backend.excecao.ExcecaoProibido;
import com.reservas.backend.excecao.ExcecaoRegraNegocio;
import com.reservas.backend.repositorio.RecursoRepositorio;
import com.reservas.backend.repositorio.ReservaRepositorio;
import com.reservas.backend.repositorio.UsuarioRepositorio;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReservaServico {
    private final ReservaRepositorio reservaRepositorio;
    private final RecursoRepositorio recursoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ReservaServico(ReservaRepositorio reservaRepositorio,
                          RecursoRepositorio recursoRepositorio,
                          UsuarioRepositorio usuarioRepositorio) {
        this.reservaRepositorio = reservaRepositorio;
        this.recursoRepositorio = recursoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    // usuarioId vem de quem está logado (ver ReservaControlador), não do corpo da requisição
    public RespostaReserva criar(RequisicaoReserva requisicao, Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Usuário " + usuarioId + " não encontrado"));

        // Bloqueio: duas requisições simultâneas para o mesmo recurso esperam uma pela outra
        Recurso recurso = recursoRepositorio.buscarPorIdComBloqueio(requisicao.recursoId())
            .orElseThrow(() -> new ExcecaoNaoEncontrado(
                "Recurso " + requisicao.recursoId() + " não encontrado"));

        if (!recurso.isAtivo()) {
            throw new ExcecaoRegraNegocio("Recurso '" + recurso.getNome() + "' está inativo");
        }

        long conflitos = reservaRepositorio.contarConflitos( // reserva conflito
            recurso.getId(), requisicao.dataInicio(), requisicao.dataFim());
        if (conflitos > 0) {
            throw new ExcecaoConflito("Recurso '" + recurso.getNome() + "' já está reservado nesse período");
        }

        Reserva reserva = new Reserva(recurso, usuario,
            requisicao.dataInicio(), requisicao.dataFim(), requisicao.observacao());
        return paraResposta(reservaRepositorio.save(reserva));
    }

    @Transactional(readOnly = true)
    public RespostaReserva buscarPorId(Long id) {
        return paraResposta(buscarReserva(id));
    }

    // Todos os filtros são opcionais: só os informados entram no WHERE
    @Transactional(readOnly = true)
    public List<RespostaReserva> listar(LocalDate data, StatusReserva status, Long recursoId, TipoRecurso tipo) {
        Specification<Reserva> filtro = (raiz, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (data != null) {
                // Reservas que acontecem naquele dia: mesma regra de sobreposição, contra [00:00, dia seguinte 00:00)
                condicoes.add(cb.lessThan(raiz.get("dataInicio"), data.plusDays(1).atStartOfDay()));
                condicoes.add(cb.greaterThan(raiz.get("dataFim"), data.atStartOfDay()));
            }
            if (status != null) {
                condicoes.add(cb.equal(raiz.get("status"), status));
            }
            if (recursoId != null) {
                condicoes.add(cb.equal(raiz.get("recurso").get("id"), recursoId));
            }
            if (tipo != null) {
                // O tipo fica no recurso, então a condição passa pelo JOIN reserva -> recurso
                condicoes.add(cb.equal(raiz.get("recurso").get("tipo"), tipo));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return reservaRepositorio.findAll(filtro, Sort.by("dataInicio", "id")).stream()
            .map(this::paraResposta).toList();
    }

    // Só quem fez a reserva ou um administrador pode cancelar
    public RespostaReserva cancelar(Long id, String emailDeQuemCancela) {
        Reserva reserva = buscarReserva(id);
        Usuario quemCancela = usuarioRepositorio.buscarPorEmail(emailDeQuemCancela)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Usuário não encontrado"));

        boolean ehDono = reserva.getUsuario().getId().equals(quemCancela.getId());
        if (!ehDono && !quemCancela.isAdministrador()) {
            throw new ExcecaoProibido("Só quem fez a reserva ou um administrador pode cancelá-la");
        }

        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ExcecaoConflito("Reserva " + id + " já está cancelada");
        }
        reserva.cancelar();
        return paraResposta(reserva);
    }

    // Exclui a reserva de vez (some do histórico e do relatório): só administrador
    public void excluir(Long id, String emailDeQuemExclui) {
        Usuario quemExclui = usuarioRepositorio.buscarPorEmail(emailDeQuemExclui)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Usuário não encontrado"));
        if (!quemExclui.isAdministrador()) {
            throw new ExcecaoProibido("Só um administrador pode excluir uma reserva");
        }
        reservaRepositorio.delete(buscarReserva(id));
    }

    private Reserva buscarReserva(Long id) {
        return reservaRepositorio.findById(id)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Reserva " + id + " não encontrada"));
    }

    private RespostaReserva paraResposta(Reserva r) {
        return new RespostaReserva(
            r.getId(),
            r.getRecurso().getId(),
            r.getRecurso().getNome(),
            r.getRecurso().getTipo(),
            r.getUsuario().getId(),
            r.getUsuario().getNome(),
            r.getUsuario().getDepartamento(),
            r.getDataInicio(),
            r.getDataFim(),
            r.getObservacao(),
            r.getStatus());
    }
}