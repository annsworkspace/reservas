import { DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { Reserva } from '../../modelos/modelos';
import { AutenticacaoServico } from '../../services/autenticacao-servico';
import { CabecalhoServico } from '../../services/cabecalho-servico';
import { mensagemDeErro } from '../../services/erros';
import { FiltroReservas, ReservaServico } from '../../services/reserva-servico';

type Aba = 'historico' | 'calendario';

// Um quadradinho do calendário
interface DiaCalendario {
  chave: string; // "2026-12-15"
  numero: number; // 15
  doMesMostrado: boolean; // false para os dias do mês anterior/seguinte que completam a semana
  hoje: boolean;
  reservas: Reserva[];
}

const SEM_FILTRO: FiltroReservas = { data: '', status: '', recursoId: null, tipo: '' };

const NOMES_DOS_MESES = [
  'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
  'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro',
];

// "2026-12-15" no horário local (toISOString usaria UTC e poderia trocar o dia)
function paraChave(data: Date): string {
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${data.getFullYear()}-${mes}-${dia}`;
}

function primeiroDiaDoMes(data: Date): Date {
  return new Date(data.getFullYear(), data.getMonth(), 1);
}

@Component({
  imports: [DatePipe],
  selector: 'app-painel',
  styleUrl: './painel.css',
  templateUrl: './painel.html',
})
export class Painel {
  protected readonly usuario = inject(AutenticacaoServico).usuarioAtual;
  // Uma única busca de todas as reservas; as duas abas filtram na tela
  protected readonly reservas = inject(ReservaServico).listar(signal(SEM_FILTRO));
  protected readonly mensagemDeErro = mensagemDeErro;

  protected readonly aba = signal<Aba>('historico');

  constructor() {
    // Nesta página o cabeçalho usa o banner laranja; ao sair, volta ao padrão
    const cabecalho = inject(CabecalhoServico);
    cabecalho.tema.set('laranja');
    inject(DestroyRef).onDestroy(() => cabecalho.tema.set('padrao'));
  }

  // ---------- Aba "Minhas reservas passadas" ----------

  // Reservas de quem está logado que já terminaram, da mais recente para a mais antiga
  protected readonly historico = computed(() => {
    const eu = this.usuario();
    const agora = new Date();
    return this.reservas
      .value()
      .filter((reserva) => reserva.usuarioId === eu?.id && new Date(reserva.dataFim) < agora)
      .sort((a, b) => b.dataInicio.localeCompare(a.dataInicio));
  });

  // ---------- Aba "Calendário" ----------

  protected readonly mesMostrado = signal(primeiroDiaDoMes(new Date()));

  protected readonly tituloDoMes = computed(() => {
    const mes = this.mesMostrado();
    return `${NOMES_DOS_MESES[mes.getMonth()]} de ${mes.getFullYear()}`;
  });

  // Reservas confirmadas (de todo mundo) agrupadas pelo dia em que começam
  private readonly reservasPorDia = computed(() => {
    const porDia = new Map<string, Reserva[]>();
    const confirmadas = this.reservas
      .value()
      .filter((reserva) => reserva.status === 'CONFIRMADA')
      .sort((a, b) => a.dataInicio.localeCompare(b.dataInicio));

    for (const reserva of confirmadas) {
      const chave = reserva.dataInicio.slice(0, 10); // "2026-12-15T09:00:00" -> "2026-12-15"
      const doDia = porDia.get(chave) ?? [];
      doDia.push(reserva);
      porDia.set(chave, doDia);
    }
    return porDia;
  });

  // A grade do mês: semanas de domingo a sábado
  protected readonly semanas = computed(() => {
    const inicioDoMes = this.mesMostrado();
    const porDia = this.reservasPorDia();
    const hoje = paraChave(new Date());

    // Volta até o domingo da semana do dia 1
    const dia = new Date(inicioDoMes);
    dia.setDate(1 - inicioDoMes.getDay());

    const semanas: DiaCalendario[][] = [];
    do {
      const semana: DiaCalendario[] = [];
      for (let i = 0; i < 7; i++) {
        const chave = paraChave(dia);
        semana.push({
          chave,
          numero: dia.getDate(),
          doMesMostrado: dia.getMonth() === inicioDoMes.getMonth(),
          hoje: chave === hoje,
          reservas: porDia.get(chave) ?? [],
        });
        dia.setDate(dia.getDate() + 1);
      }
      semanas.push(semana);
    } while (dia.getMonth() === inicioDoMes.getMonth());

    return semanas;
  });

  protected readonly diasDaSemana = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];

  protected mudarMes(quantos: number): void {
    const atual = this.mesMostrado();
    this.mesMostrado.set(new Date(atual.getFullYear(), atual.getMonth() + quantos, 1));
  }

  protected irParaHoje(): void {
    this.mesMostrado.set(primeiroDiaDoMes(new Date()));
  }
}
