package com.reservas.backend.repositorio;

import com.reservas.backend.entidade.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u order by u.nome")
    List<Usuario> listarOrdenadosPorNome();
}
