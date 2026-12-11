package com.reservas.backend.servico;

import com.reservas.backend.dto.RespostaUsoRecurso;
import com.reservas.backend.excecao.ExcecaoRegraNegocio;
import com.reservas.backend.repositorio.RelatorioRepositorio;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RelatorioServico {
    private final RelatorioRepositorio repositorio;

    public RelatorioServico(RelatorioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // mes/ano são opcionais: sem eles, usa o mês atual
    public List<RespostaUsoRecurso> maisUtilizados(Integer mes, Integer ano) {
        YearMonth agora = YearMonth.now();
        int mesEscolhido = mes != null ? mes : agora.getMonthValue();
        int anoEscolhido = ano != null ? ano : agora.getYear();
        if (mesEscolhido < 1 || mesEscolhido > 12) {
            throw new ExcecaoRegraNegocio("Mês inválido: " + mesEscolhido);
        }
        if (anoEscolhido < 1 || anoEscolhido > 9999) {
            throw new ExcecaoRegraNegocio("Ano inválido: " + anoEscolhido);
        }
        YearMonth periodo = YearMonth.of(anoEscolhido, mesEscolhido);
        // [primeiro dia 00:00, primeiro dia do mês seguinte 00:00)
        return repositorio.rankingDeUso(
            periodo.atDay(1).atStartOfDay(),
            periodo.plusMonths(1).atDay(1).atStartOfDay());
    }
}
