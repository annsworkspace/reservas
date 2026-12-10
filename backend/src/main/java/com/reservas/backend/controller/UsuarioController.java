package com.reservas.backend.controller;

import com.reservas.backend.dto.UsuarioResponse;
import com.reservas.backend.service.UsuarioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // Fills the "who is booking" selection in the booking form
    @GetMapping
    public List<UsuarioResponse> list() {
        return service.findAll();
    }
}
