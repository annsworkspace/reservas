package com.reservas.backend.repository;

import com.reservas.backend.entity.Reserva;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long>, JpaSpecificationExecutor<Reserva> {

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

    // Same findAll that JpaSpecificationExecutor provides, but also loading recurso and usuario
    // in the same query (the guide's "listing with JOIN")
    @Override
    @EntityGraph(attributePaths = {"recurso", "usuario"})
    List<Reserva> findAll(Specification<Reserva> filtro, Sort sort);
}