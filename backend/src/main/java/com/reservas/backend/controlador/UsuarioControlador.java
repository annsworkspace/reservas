package com.reservas.backend.controlador;

import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.excecao.ExcecaoProibido;
import com.reservas.backend.servico.UsuarioServico;
import java.util.List;
import org.springframework.security.core.Authentication;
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

    // Lista todos os usuários cadastrados: só administrador
    @GetMapping
    public List<RespostaUsuario> listar(Authentication autenticacao) {
        if (!servico.buscarPorEmail(autenticacao.getName()).administrador()) {
            throw new ExcecaoProibido("Só um administrador pode ver a lista de usuários");
        }
        return servico.listar();
    }
}