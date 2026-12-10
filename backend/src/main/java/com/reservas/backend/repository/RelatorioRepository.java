package com.reservas.backend.repository;

import com.reservas.backend.dto.UsoRecursoResponse;
import com.reservas.backend.entity.Recurso;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

// Read-only queries for reports. Extends the bare Repository: no save/delete needed here
public interface RelatorioRepository extends Repository<Recurso, Long> {

    // The guide's report: COUNT + LEFT JOIN + GROUP BY, filtered by month.
    // LEFT JOIN keeps recursos with 0 reservations; the month and status filters are in the ON,
    // not in a WHERE, otherwise those recursos would disappear.
    @Query("""
        select new com.reservas.backend.dto.UsoRecursoResponse(rc.id, rc.nome, rc.tipo, count(rv.id))
        from Recurso rc
        left join Reserva rv
               on rv.recurso = rc
              and rv.status = com.reservas.backend.entity.StatusReserva.CONFIRMADA
              and rv.dataInicio >= :inicioMes
              and rv.dataInicio < :inicioProximoMes
        group by rc.id, rc.nome, rc.tipo
        order by count(rv.id) desc, rc.nome
        """)
    List<UsoRecursoResponse> rankingDeUso(@Param("inicioMes") LocalDateTime inicioMes,
    @Param("inicioProximoMes") LocalDateTime inicioProximoMes);
}