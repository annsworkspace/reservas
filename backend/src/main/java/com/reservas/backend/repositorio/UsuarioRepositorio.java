package com.reservas.backend.repositorio;

import com.reservas.backend.entidade.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u order by u.nome")
    List<Usuario> listarOrdenadosPorNome();

    // E-mails são gravados sempre em minúsculas (ver RequisicaoCadastro), então basta comparar direto
    @Query("select u from Usuario u where u.email = :email")
    Optional<Usuario> buscarPorEmail(@Param("email") String email);

    @Query("select case when count(u) > 0 then true else false end from Usuario u where u.email = :email")
    boolean existeComEmail(@Param("email") String email);

    @Query("select case when count(u) > 0 then true else false end from Usuario u where u.email = :email and u.id <> :id")
    boolean existeComEmailEmOutroUsuario(@Param("email") String email, @Param("id") Long id);
}