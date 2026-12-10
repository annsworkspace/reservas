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
          and r.status = com.reservas.backend.entity.StatusReserva.ATIVA
          and r.inicio < :fim
          and r.fim > :inicio
        """)
    long contarConflitos(@Param("recursoId") Long recursoId,
                         @Param("inicio") LocalDateTime inicio,
                         @Param("fim") LocalDateTime fim);

    // @EntityGraph loads the recurso in the same query (avoids one extra query per row)
    @EntityGraph(attributePaths = "recurso")
    List<Reserva> findAllByOrderByInicioAsc();

    @EntityGraph(attributePaths = "recurso")
    List<Reserva> findByRecursoIdOrderByInicioAsc(Long recursoId);
}