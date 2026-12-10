package com.reservas.backend.controller;

import com.reservas.backend.dto.RecursoRequest;
import com.reservas.backend.dto.RecursoResponse;
import com.reservas.backend.service.RecursoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.reservas.backend.entity.TipoRecurso;

@RestController
@RequestMapping("/api/recursos")
public class RecursoController {
    private final RecursoService service;

    public RecursoController(RecursoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RecursoResponse> create(@Valid @RequestBody RecursoRequest request) {
        RecursoResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public RecursoResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping
    public List<RecursoResponse> list(@RequestParam(required = false) TipoRecurso tipo,
        @RequestParam(defaultValue = "false") boolean incluirInativos) {
        return service.findAll(tipo, incluirInativos);
    }

    @PutMapping("/{id}")
    public RecursoResponse update(@PathVariable Long id, @Valid @RequestBody RecursoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }
}