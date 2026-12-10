package com.reservas.backend.service;

import com.reservas.backend.dto.UsuarioResponse;
import com.reservas.backend.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public List<UsuarioResponse> findAll() {
        return repository.findAllByOrderByNomeAsc().stream()
            .map(u -> new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getDepartamento()))
            .toList();
    }
}
