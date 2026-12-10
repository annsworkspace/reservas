package com.reservas.backend.service;

import com.reservas.backend.entity.TipoRecurso;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.reservas.backend.dto.RecursoRequest;
import com.reservas.backend.dto.RecursoResponse;
import com.reservas.backend.entity.Recurso;
import com.reservas.backend.exception.ConflictException;
import com.reservas.backend.exception.ResourceNotFoundException;
import com.reservas.backend.repository.RecursoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecursoService {
    private final RecursoRepository repository;

    public RecursoService(RecursoRepository repository) {
        this.repository = repository;
    }

    public RecursoResponse create(RecursoRequest request) {
        if (repository.existsByNomeIgnoreCase(request.nome())) {
            throw new ConflictException("Já existe um recurso com o nome '" + request.nome() + "'");
        }
        Recurso recurso = new Recurso(request.nome(), request.tipo(), request.capacidade());
        return toResponse(repository.save(recurso));
    }

    @Transactional(readOnly = true)
    public RecursoResponse findById(Long id) {
        return toResponse(getRecurso(id));
    }

        @Transactional(readOnly = true)
    public List<RecursoResponse> findAll(TipoRecurso tipo, boolean incluirInativos) {
        // Builds "WHERE ..." from the filters that were given; null filters are left out
        Specification<Recurso> filtro = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (tipo != null) {
                condicoes.add(cb.equal(root.get("tipo"), tipo));
            }
            if (!incluirInativos) {
                condicoes.add(cb.isTrue(root.get("ativo")));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return repository.findAll(filtro, Sort.by("nome")).stream().map(this::toResponse).toList();
    }

    public RecursoResponse update(Long id, RecursoRequest request) {
        Recurso recurso = getRecurso(id);
        if (repository.existsByNomeIgnoreCaseAndIdNot(request.nome(), id)) {
            throw new ConflictException("Já existe um recurso com o nome '" + request.nome() + "'");
        }
        recurso.setNome(request.nome());
        recurso.setTipo(request.tipo());
        recurso.setCapacidade(request.capacidade());
        return toResponse(recurso);   // no save() needed: the transaction saves it
    }

    // Deactivates instead of deleting: reservations will point to this recurso
    public void desativar(Long id) {
        getRecurso(id).setAtivo(false);
    }

    // Package-visible: ReservaService will use this in step 4b
    Recurso getRecurso(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Recurso " + id + " não encontrado"));
    }

    private RecursoResponse toResponse(Recurso r) {
        return new RecursoResponse(r.getId(), r.getNome(), r.getTipo(), r.getCapacidade(), r.isAtivo());
    }
}