package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RespostaRecurso;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.excecao.ExcecaoProibido;
import com.reservas.backend.servico.RecursoServico;
import com.reservas.backend.servico.UsuarioServico;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/recursos")
public class RecursoControlador {
    private final RecursoServico servico;
    private final UsuarioServico usuarioServico;

    public RecursoControlador(RecursoServico servico, UsuarioServico usuarioServico) {
        this.servico = servico;
        this.usuarioServico = usuarioServico;
    }

    @PostMapping
    public ResponseEntity<RespostaRecurso> criar(@Valid @RequestBody RequisicaoRecurso requisicao) {
        RespostaRecurso criado = servico.criar(requisicao);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(localizacao).body(criado);
    }

    @GetMapping("/{id}")
    public RespostaRecurso buscar(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }

    @GetMapping
    public List<RespostaRecurso> listar(@RequestParam(required = false) TipoRecurso tipo,
                                        @RequestParam(defaultValue = "false") boolean incluirInativos) {
        return servico.listar(tipo, incluirInativos);
    }

    // Só administrador pode editar um recurso
    @PutMapping("/{id}")
    public RespostaRecurso atualizar(@PathVariable Long id, @Valid @RequestBody RequisicaoRecurso requisicao,
                                     Authentication autenticacao) {
        exigirAdministrador(autenticacao, "editar");
        return servico.atualizar(id, requisicao);
    }

    // Só administrador pode desativar um recurso
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id, Authentication autenticacao) {
        exigirAdministrador(autenticacao, "desativar");
        servico.desativar(id);
        return ResponseEntity.noContent().build();
    }

    // Lança 403 (ExcecaoProibido) se quem está logado não for administrador
    private void exigirAdministrador(Authentication autenticacao, String acao) {
        if (!usuarioServico.buscarPorEmail(autenticacao.getName()).administrador()) {
            throw new ExcecaoProibido("Só um administrador pode " + acao + " recursos");
        }
    }
}