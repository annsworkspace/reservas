package com.reservas.backend.service;

import com.reservas.backend.dto.UsoRecursoResponse;
import com.reservas.backend.exception.BusinessRuleException;
import com.reservas.backend.repository.RelatorioRepository;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RelatorioService {
    private final RelatorioRepository repository;

    public RelatorioService(RelatorioRepository repository) {
        this.repository = repository;
    }

    // mes/ano are optional: without them, the current month is used
    public List<UsoRecursoResponse> maisUtilizados(Integer mes, Integer ano) {
        YearMonth agora = YearMonth.now();
        YearMonth periodo;
        try {
            periodo = YearMonth.of(ano != null ? ano : agora.getYear(), mes != null ? mes : agora.getMonthValue());
        } catch (DateTimeException e) {
            throw new BusinessRuleException("Mês inválido: " + mes);
        }
        // [first day 00:00, first day of next month 00:00)
        return repository.rankingDeUso(
            periodo.atDay(1).atStartOfDay(),
            periodo.plusMonths(1).atDay(1).atStartOfDay());
    }
}