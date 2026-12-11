package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoRecurso;
import com.reservas.backend.dto.RespostaRecurso;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.servico.RecursoServico;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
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

    public RecursoControlador(RecursoServico servico) {
        this.servico = servico;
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

    @PutMapping("/{id}")
    public RespostaRecurso atualizar(@PathVariable Long id, @Valid @RequestBody RequisicaoRecurso requisicao) {
        return servico.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        servico.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
