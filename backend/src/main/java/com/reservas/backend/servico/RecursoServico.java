package com.reservas.backend.servico;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RespostaRecurso;
import com.reservas.backend.entidade.Recurso;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.excecao.ExcecaoConflito;
import com.reservas.backend.excecao.ExcecaoNaoEncontrado;
import com.reservas.backend.repositorio.RecursoRepositorio;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecursoServico {
    private final RecursoRepositorio repositorio;

    public RecursoServico(RecursoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public RespostaRecurso criar(RequisicaoRecurso requisicao) {
        if (repositorio.existeComNome(requisicao.nome())) {
            throw new ExcecaoConflito("Já existe um recurso com o nome '" + requisicao.nome() + "'");
        }
        Recurso recurso = new Recurso(requisicao.nome(), requisicao.tipo(), requisicao.capacidade());
        return paraResposta(repositorio.save(recurso));
    }

    @Transactional(readOnly = true)
    public RespostaRecurso buscarPorId(Long id) {
        return paraResposta(buscarRecurso(id));
    }

    // Monta o "WHERE ..." a partir dos filtros informados; filtros nulos ficam de fora
    @Transactional(readOnly = true)
    public List<RespostaRecurso> listar(TipoRecurso tipo, boolean incluirInativos) {
        Specification<Recurso> filtro = (raiz, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (tipo != null) {
                condicoes.add(cb.equal(raiz.get("tipo"), tipo));
            }
            if (!incluirInativos) {
                condicoes.add(cb.isTrue(raiz.get("ativo")));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repositorio.findAll(filtro, Sort.by("nome")).stream().map(this::paraResposta).toList();
    }

    public RespostaRecurso atualizar(Long id, RequisicaoRecurso requisicao) {
        Recurso recurso = buscarRecurso(id);
        if (repositorio.existeComNomeEmOutroRecurso(requisicao.nome(), id)) {
            throw new ExcecaoConflito("Já existe um recurso com o nome '" + requisicao.nome() + "'");
        }
        recurso.setNome(requisicao.nome());
        recurso.setTipo(requisicao.tipo());
        recurso.setCapacidade(requisicao.capacidade());
        return paraResposta(recurso);   // não precisa de save(): a transação grava a alteração
    }

    // Desativa em vez de excluir: reservas antigas continuam apontando para este recurso
    public void desativar(Long id) {
        buscarRecurso(id).setAtivo(false);
    }

    private Recurso buscarRecurso(Long id) {
        return repositorio.findById(id)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Recurso " + id + " não encontrado"));
    }

    private RespostaRecurso paraResposta(Recurso r) {
        return new RespostaRecurso(r.getId(), r.getNome(), r.getTipo(), r.getCapacidade(), r.isAtivo());
    }
}
