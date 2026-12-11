package com.reservas.backend.controlador;

import com.reservas.backend.dto.RespostaUsoRecurso;
import com.reservas.backend.servico.RelatorioServico;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioControlador {
    private final RelatorioServico servico;

    public RelatorioControlador(RelatorioServico servico) {
        this.servico = servico;
    }

    // GET /api/relatorios/mais-utilizados?mes=12&ano=2026
    @GetMapping("/mais-utilizados")
    public List<RespostaUsoRecurso> maisUtilizados(@RequestParam(required = false) Integer mes,
                                                   @RequestParam(required = false) Integer ano) {
        return servico.maisUtilizados(mes, ano);
    }
}
