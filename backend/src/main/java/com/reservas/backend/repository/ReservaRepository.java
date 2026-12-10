package com.reservas.backend.repository;

import com.reservas.backend.entity.Reserva;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Two periods overlap when: existing.inicio < new.fim AND existing.fim > new.inicio
    @Query("""
        select count(r) from Reserva r
        where r.recurso.id = :recursoId
          and r.status = com.reservas.backend.entity.StatusReserva.CONFIRMADA
          and r.dataInicio < :dataFim
          and r.dataFim > :dataInicio
        """)
    long contarConflitos(@Param("recursoId") Long recursoId,
                         @Param("dataInicio") LocalDateTime dataInicio,
                         @Param("dataFim") LocalDateTime dataFim);

    // Loads recurso AND usuario in the same query (the guide's "listing with JOIN")
    @EntityGraph(attributePaths = {"recurso", "usuario"})
    List<Reserva> findAllByOrderByDataInicioAsc();

    @EntityGraph(attributePaths = {"recurso", "usuario"})
    List<Reserva> findByRecursoIdOrderByDataInicioAsc(Long recursoId);
}