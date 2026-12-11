package com.reservas.backend.controlador;

import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.servico.UsuarioServico;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {
    private final UsuarioServico servico;

    public UsuarioControlador(UsuarioServico servico) {
        this.servico = servico;
    }

    // Preenche a seleção de "quem está reservando" no formulário de reserva
    @GetMapping
    public List<RespostaUsuario> listar() {
        return servico.listar();
    }
}
