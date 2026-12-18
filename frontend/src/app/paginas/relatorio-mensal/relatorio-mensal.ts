import { Component, computed, inject, signal } from '@angular/core';
import { UsoRecurso } from '../../modelos/modelos';
import { mensagemDeErro } from '../../services/erros';
import { RelatorioServico } from '../../services/relatorio-servico';

// "2026-12" a partir de uma data
function paraMesAno(data: Date): string {
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  return `${data.getFullYear()}-${mes}`;
}

const formatoMes = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric' });

@Component({
  imports: [],
  selector: 'app-relatorio-mensal',
  styleUrl: './relatorio-mensal.css',
  templateUrl: './relatorio-mensal.html',
})
export class RelatorioMensal {
  private readonly servico = inject(RelatorioServico);

  protected readonly mesAno = signal(paraMesAno(new Date()));
  protected readonly ranking = this.servico.maisUtilizados(this.mesAno);
  protected readonly mensagemDeErro = mensagemDeErro;

  // "dezembro de 2026"
  protected readonly nomeDoMes = computed(() => {
    const [ano, mes] = this.mesAno().split('-').map(Number);
    return formatoMes.format(new Date(ano, mes - 1, 1));
  });

  protected readonly total = computed(() =>
    this.ranking.value().reduce((soma, item) => soma + item.totalReservas, 0),
  );

  // A maior barra ocupa a largura toda; as outras são proporcionais a ela
  private readonly maior = computed(() =>
    Math.max(1, ...this.ranking.value().map((item) => item.totalReservas)),
  );

  protected largura(item: UsoRecurso): number {
    return (item.totalReservas / this.maior()) * 100;
  }

  protected mudarMes(valor: string): void {
    if (valor) {
      this.mesAno.set(valor);
    }
  }

  // -1 = mês anterior, +1 = próximo mês
  protected andarMeses(quantos: number): void {
    const [ano, mes] = this.mesAno().split('-').map(Number);
    this.mesAno.set(paraMesAno(new Date(ano, mes - 1 + quantos, 1)));
  }
}