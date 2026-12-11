package com.reservas.backend.repositorio;

import com.reservas.backend.entidade.Reserva;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepositorio extends JpaRepository<Reserva, Long>, JpaSpecificationExecutor<Reserva> {

    // Dois períodos se sobrepõem quando: existente.inicio < nova.fim E existente.fim > nova.inicio
    @Query("""
        select count(r) from Reserva r
        where r.recurso.id = :recursoId
          and r.status = com.reservas.backend.entidade.StatusReserva.CONFIRMADA
          and r.dataInicio < :dataFim
          and r.dataFim > :dataInicio
        """)
    long contarConflitos(@Param("recursoId") Long recursoId,
                         @Param("dataInicio") LocalDateTime dataInicio,
                         @Param("dataFim") LocalDateTime dataFim);

    // O mesmo findAll do JpaSpecificationExecutor, mas já carregando recurso e usuario
    // na mesma consulta (a "listagem com JOIN" do guia)
    @Override
    @EntityGraph(attributePaths = {"recurso", "usuario"})
    List<Reserva> findAll(Specification<Reserva> filtro, Sort ordenacao);
}
