package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoReserva;
import com.reservas.backend.dto.RespostaReserva;
import com.reservas.backend.entidade.StatusReserva;
import com.reservas.backend.servico.ReservaServico;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.reservas.backend.entidade.TipoRecurso;

@RestController
@RequestMapping("/api/reservas")
public class ReservaControlador {
    private final ReservaServico servico;

    public ReservaControlador(ReservaServico servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<RespostaReserva> criar(@Valid @RequestBody RequisicaoReserva requisicao) {
        RespostaReserva criada = servico.criar(requisicao);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(localizacao).body(criada);
    }

    @GetMapping("/{id}")
    public RespostaReserva buscar(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }

    @PatchMapping("/{id}/cancelar")
    public RespostaReserva cancelar(@PathVariable Long id) {
        return servico.cancelar(id);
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
