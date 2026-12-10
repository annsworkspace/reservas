package com.reservas.backend.service;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.reservas.backend.dto.ReservaRequest;
import com.reservas.backend.dto.ReservaResponse;
import com.reservas.backend.entity.Recurso;
import com.reservas.backend.entity.Reserva;
import com.reservas.backend.entity.StatusReserva;
import com.reservas.backend.entity.Usuario;
import com.reservas.backend.exception.BusinessRuleException;
import com.reservas.backend.exception.ConflictException;
import com.reservas.backend.exception.ResourceNotFoundException;
import com.reservas.backend.repository.RecursoRepository;
import com.reservas.backend.repository.ReservaRepository;
import com.reservas.backend.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final RecursoRepository recursoRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository,
                          RecursoRepository recursoRepository,
                          UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.recursoRepository = recursoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ReservaResponse create(ReservaRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Usuário " + request.usuarioId() + " não encontrado"));

        // Lock: two simultaneous requests for the same recurso wait for each other
        Recurso recurso = recursoRepository.findByIdComLock(request.recursoId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Recurso " + request.recursoId() + " não encontrado"));

        if (!recurso.isAtivo()) {
            throw new BusinessRuleException("Recurso '" + recurso.getNome() + "' está inativo");
        }

        long conflitos = reservaRepository.contarConflitos(
            recurso.getId(), request.dataInicio(), request.dataFim());
        if (conflitos > 0) {
            throw new ConflictException("Recurso '" + recurso.getNome() + "' já está reservado nesse período");
        }

        Reserva reserva = new Reserva(recurso, usuario,
            request.dataInicio(), request.dataFim(), request.observacao());
        return toResponse(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public ReservaResponse findById(Long id) {
        return toResponse(getReserva(id));
    }

        // Every filter is optional: only the ones given become part of the WHERE
    @Transactional(readOnly = true)
    public List<ReservaResponse> findAll(LocalDate data, StatusReserva status, Long recursoId) {
        Specification<Reserva> filtro = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (data != null) {
                // Reservations that happen on that day: same overlap rule, against [00:00, next day 00:00)
                condicoes.add(cb.lessThan(root.get("dataInicio"), data.plusDays(1).atStartOfDay()));
                condicoes.add(cb.greaterThan(root.get("dataFim"), data.atStartOfDay()));
            }
            if (status != null) {
                condicoes.add(cb.equal(root.get("status"), status));
            }
            if (recursoId != null) {
                condicoes.add(cb.equal(root.get("recurso").get("id"), recursoId));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        return reservaRepository.findAll(filtro, Sort.by("dataInicio")).stream()
            .map(this::toResponse).toList();
    }

    public ReservaResponse cancelar(Long id) {
        Reserva reserva = getReserva(id);
        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ConflictException("Reserva " + id + " já está cancelada");
        }
        reserva.cancelar();
        return toResponse(reserva);
    }

    private Reserva getReserva(Long id) {
        return reservaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reserva " + id + " não encontrada"));
    }

    private ReservaResponse toResponse(Reserva r) {
        return new ReservaResponse(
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