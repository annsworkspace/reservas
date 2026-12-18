package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoUsuario;
import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.excecao.ExcecaoProibido;
import com.reservas.backend.servico.UsuarioServico;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Tudo aqui é só para administrador
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {
    private final UsuarioServico servico;

    public UsuarioControlador(UsuarioServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<RespostaUsuario> listar(Authentication autenticacao) {
        exigirAdministrador(autenticacao);
        return servico.listar();
    }

    @GetMapping("/{id}")
    public RespostaUsuario buscar(@PathVariable Long id, Authentication autenticacao) {
        exigirAdministrador(autenticacao);
        return servico.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public RespostaUsuario atualizar(@PathVariable Long id, @Valid @RequestBody RequisicaoUsuario requisicao,
                                     Authentication autenticacao) {
        exigirAdministrador(autenticacao);
        return servico.atualizar(id, requisicao, autenticacao.getName());
    }

    // Lança 403 (ExcecaoProibido) se quem está logado não for administrador
    private void exigirAdministrador(Authentication autenticacao) {
        if (!servico.buscarPorEmail(autenticacao.getName()).administrador()) {
            throw new ExcecaoProibido("Só um administrador pode gerenciar usuários");
        }
    }
}