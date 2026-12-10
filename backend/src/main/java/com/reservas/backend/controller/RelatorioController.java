package com.reservas.backend.controller;

import com.reservas.backend.dto.UsoRecursoResponse;
import com.reservas.backend.service.RelatorioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {
    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    // GET /api/relatorios/mais-utilizados?mes=12&ano=2026
    @GetMapping("/mais-utilizados")
    public List<UsoRecursoResponse> maisUtilizados(@RequestParam(required = false) Integer mes,
                                                   @RequestParam(required = false) Integer ano) {
        return service.maisUtilizados(mes, ano);
    }
}