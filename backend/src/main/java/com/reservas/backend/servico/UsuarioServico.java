package com.reservas.backend.servico;

import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioServico {
    private final UsuarioRepositorio repositorio;

    public UsuarioServico(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<RespostaUsuario> listar() {
        return repositorio.listarOrdenadosPorNome().stream()
            .map(u -> new RespostaUsuario(u.getId(), u.getNome(), u.getEmail(), u.getDepartamento()))
            .toList();
    }
}
