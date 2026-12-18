package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaReserva;
import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.entidade.TipoRecurso;
import com.reservas.backend.servico.ReservaServico;
import com.reservas.backend.servico.UsuarioServico;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/reservas")
public class ReservaControlador {
    private final ReservaServico servico;
    private final UsuarioServico usuarioServico;

    public ReservaControlador(ReservaServico servico, UsuarioServico usuarioServico) {
        this.servico = servico;
        this.usuarioServico = usuarioServico;
    }

    @PostMapping
    public ResponseEntity<RespostaReserva> criar(@Valid @RequestBody RequisicaoReserva requisicao,
                                                 Authentication autenticacao) {
        // Quem reserva é sempre quem está logado: o usuário não vem mais no corpo da requisição
        Long usuarioId = usuarioServico.buscarPorEmail(autenticacao.getName()).id();
        RespostaReserva criada = servico.criar(requisicao, usuarioId);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(localizacao).body(criada);
    }

    @GetMapping("/{id}")
    public RespostaReserva buscar(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }

    @PatchMapping("/{id}/cancelar")
    public RespostaReserva cancelar(@PathVariable Long id, Authentication autenticacao) {
        return servico.cancelar(id, autenticacao.getName()); // getName() é o e-mail de quem está logado
    }

    // Exclusão definitiva: só administrador (cancelar continua existindo para os outros casos)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, Authentication autenticacao) {
        servico.excluir(id, autenticacao.getName());
        return ResponseEntity.noContent().build();   // 204: excluiu, não tem corpo para devolver
    }

    @GetMapping
    public List<RespostaReserva> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) StatusReserva status,
            @RequestParam(required = false) Long recursoId,
            @RequestParam(required = false) TipoRecurso tipo) {
        return servico.listar(data, status, recursoId, tipo);
    }

}