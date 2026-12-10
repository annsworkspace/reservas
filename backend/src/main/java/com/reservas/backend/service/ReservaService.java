package com.reservas.backend.service;

import com.reservas.backend.dto.ReservaRequest;
import com.reservas.backend.dto.ReservaResponse;
import com.reservas.backend.entity.Recurso;
import com.reservas.backend.entity.Reserva;
import com.reservas.backend.entity.StatusReserva;
import com.reservas.backend.exception.ConflictException;
import com.reservas.backend.exception.ResourceNotFoundException;
import com.reservas.backend.repository.RecursoRepository;
import com.reservas.backend.repository.ReservaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final RecursoRepository recursoRepository;

    public ReservaService(ReservaRepository reservaRepository, RecursoRepository recursoRepository) {
        this.reservaRepository = reservaRepository;
        this.recursoRepository = recursoRepository;
    }

    public ReservaResponse create(ReservaRequest request) {
        Recurso recurso = recursoRepository.findByIdComLock(request.recursoId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Recurso " + request.recursoId() + " não encontrado"));

        if (!recurso.isAtivo()) {
            throw new ConflictException("Recurso '" + recurso.getNome() + "' está inativo");
        }

        long conflitos = reservaRepository.contarConflitos(recurso.getId(), request.inicio(), request.fim());
        if (conflitos > 0) {
            throw new ConflictException("Recurso '" + recurso.getNome() + "' já está reservado nesse período");
        }

        Reserva reserva = new Reserva(recurso, request.responsavel(), request.inicio(), request.fim());
        return toResponse(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public ReservaResponse findById(Long id) {
        return toResponse(getReserva(id));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> findAll(Long recursoId) {
        List<Reserva> reservas = (recursoId == null)
            ? reservaRepository.findAllByOrderByInicioAsc()
            : reservaRepository.findByRecursoIdOrderByInicioAsc(recursoId);
        return reservas.stream().map(this::toResponse).toList();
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
            r.getResponsavel(),
            r.getInicio(),
            r.getFim(),
            r.getStatus());
    }
}