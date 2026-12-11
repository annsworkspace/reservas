package com.reservas.backend.repositorio;

import com.reservas.backend.dto.RespostaUsoRecurso;
import com.reservas.backend.entidade.Recurso;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

// Consultas somente leitura para relatórios. Estende o Repository básico: não precisa de save/delete
public interface RelatorioRepositorio extends Repository<Recurso, Long> {

    // Relatório do guia: COUNT + LEFT JOIN + GROUP BY, filtrado por mês.
    // O LEFT JOIN mantém recursos com 0 reservas; os filtros de mês e status ficam no ON,
    // e não num WHERE, senão esses recursos desapareceriam.
    @Query("""
        select new com.reservas.backend.dto.RespostaUsoRecurso(rc.id, rc.nome, rc.tipo, count(rv.id))
        from Recurso rc
        left join Reserva rv
               on rv.recurso = rc
              and rv.status = com.reservas.backend.entidade.StatusReserva.CONFIRMADA
              and rv.dataInicio >= :inicioMes
              and rv.dataInicio < :inicioProximoMes
        group by rc.id, rc.nome, rc.tipo
        order by count(rv.id) desc, rc.nome
        """)
    List<RespostaUsoRecurso> rankingDeUso(@Param("inicioMes") LocalDateTime inicioMes,
                                          @Param("inicioProximoMes") LocalDateTime inicioProximoMes);
}
