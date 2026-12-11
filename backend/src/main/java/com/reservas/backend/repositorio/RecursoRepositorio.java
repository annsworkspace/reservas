package com.reservas.backend.repositorio;

import com.reservas.backend.entidade.Recurso;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// JpaSpecificationExecutor adiciona findAll(Specification, Sort): consultas montadas a partir de filtros opcionais
public interface RecursoRepositorio extends JpaRepository<Recurso, Long>, JpaSpecificationExecutor<Recurso> {

    @Query("""
        select case when count(r) > 0 then true else false end
        from Recurso r
        where lower(r.nome) = lower(:nome)
        """)
    boolean existeComNome(@Param("nome") String nome);

    @Query("""
        select case when count(r) > 0 then true else false end
        from Recurso r
        where lower(r.nome) = lower(:nome) and r.id <> :id
        """)
    boolean existeComNomeEmOutroRecurso(@Param("nome") String nome, @Param("id") Long id);

    // Bloqueia a linha do recurso até o fim da transação (SELECT ... FOR UPDATE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recurso r where r.id = :id")
    Optional<Recurso> buscarPorIdComBloqueio(@Param("id") Long id);
}
