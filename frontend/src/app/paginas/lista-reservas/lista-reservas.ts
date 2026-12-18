import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Reserva, StatusReserva, TipoRecurso } from '../../modelos/modelos';
import { AutenticacaoServico } from '../../services/autenticacao-servico';
import { mensagemDeErro } from '../../services/erros';
import { RecursoServico } from '../../services/recurso-servico';
import { RelatorioServico } from '../../services/relatorio-servico'; // 
import { FiltroReservas, ReservaServico } from '../../services/reserva-servico';

const FILTRO_VAZIO: FiltroReservas = { data: '', status: '', recursoId: null, tipo: '' };

// Quantas reservas aparecem por página da tabela
const RESERVAS_POR_PAGINA = 10;

// Com mais páginas que isso, a numeração esconde as do meio com "…"
const MAXIMO_DE_NUMEROS = 7;

// mês atual no formato que o RelatorioServico espera: "2026-12"
function mesAtual(): string {
  const hoje = new Date();
  return `${hoje.getFullYear()}-${String(hoje.getMonth() + 1).padStart(2, '0')}`;
}

@Component({
  imports: [DatePipe, RouterLink],
  selector: 'app-lista-reservas',
  styleUrl: './lista-reservas.css',
  templateUrl: './lista-reservas.html',
})
export class ListaReservas {
  private readonly servico = inject(ReservaServico);
  private readonly recursoServico = inject(RecursoServico);

  protected readonly filtro = signal<FiltroReservas>(FILTRO_VAZIO);
  protected readonly reservas = this.servico.listar(this.filtro);
  // Inclui inativos: reservas antigas podem ser de recursos já desativados
  protected readonly recursos = this.recursoServico.listar(
    signal({ tipo: '', incluirInativos: true }),
  );
  protected readonly erroAcao = signal<string | null>(null);
  // Para marcar as reservas de quem está logado com "você"
  protected readonly usuario = inject(AutenticacaoServico).usuarioAtual;
  protected readonly mensagemDeErro = mensagemDeErro;

  // "Só minhas": filtra na tela, sem nova chamada à API
  protected readonly soMinhas = signal(false);
  protected readonly reservasVisiveis = computed(() => {
    const todas = this.reservas.value();
    const eu = this.usuario();
    return this.soMinhas() && eu ? todas.filter((r) => r.usuarioId === eu.id) : todas;
  });

  // ---------- Numeração de páginas (feita na tela, sem nova chamada à API) ----------

  // Página escolhida (começa em 1). Volta para 1 sempre que um filtro muda.
  private readonly pagina = signal(1);

  protected readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.reservasVisiveis().length / RESERVAS_POR_PAGINA)),
  );

  // Se a lista encolher (ex.: depois de cancelar), não passa da última página
  protected readonly paginaAtual = computed(() => Math.min(this.pagina(), this.totalPaginas()));

  protected readonly reservasDaPagina = computed(() => {
    const inicio = (this.paginaAtual() - 1) * RESERVAS_POR_PAGINA;
    return this.reservasVisiveis().slice(inicio, inicio + RESERVAS_POR_PAGINA);
  });

  // Para o texto "11–20 de 47"
  protected readonly primeiroDaPagina = computed(
    () => (this.paginaAtual() - 1) * RESERVAS_POR_PAGINA + 1,
  );
  protected readonly ultimoDaPagina = computed(() =>
    Math.min(this.paginaAtual() * RESERVAS_POR_PAGINA, this.reservasVisiveis().length),
  );

  // Números a mostrar. Com muitas páginas: a primeira, a última, a atual e
  // as vizinhas dela; null vira "…" no lugar das que ficaram escondidas.
  // Ex.: página 6 de 12 → 1 … 5 6 7 … 12
  protected readonly numerosDePagina = computed<(number | null)[]>(() => {
    const total = this.totalPaginas();
    const atual = this.paginaAtual();
    if (total <= MAXIMO_DE_NUMEROS) {
      return Array.from({ length: total }, (_, i) => i + 1);
    }
    const visiveis = [...new Set([1, atual - 1, atual, atual + 1, total])]
      .filter((n) => n >= 1 && n <= total)
      .sort((a, b) => a - b);
    const resultado: (number | null)[] = [];
    visiveis.forEach((numero, i) => {
      if (i > 0 && numero - visiveis[i - 1] > 1) {
        resultado.push(null);
      }
      resultado.push(numero);
    });
    return resultado;
  });

  protected irParaPagina(numero: number): void {
    this.pagina.set(Math.min(Math.max(numero, 1), this.totalPaginas()));
  }

  // painel "mais usados", mesmo endpoint da página de relatório, fixo no mês atual
  protected readonly maisUsados = inject(RelatorioServico).maisUtilizados(signal(mesAtual()));

  // o ranking traz todos os recursos (até os com 0); o painel mostra só os 3 primeiros usados
  protected readonly top3 = computed(() =>
    this.maisUsados.value().filter((item) => item.totalReservas > 0).slice(0, 3),
  );

  // Cada mudança de filtro volta para a página 1
  protected mudarData(data: string): void {
    this.filtro.update((f) => ({ ...f, data }));
    this.pagina.set(1);
  }

  protected mudarStatus(status: string): void {
    this.filtro.update((f) => ({ ...f, status: status as StatusReserva | '' }));
    this.pagina.set(1);
  }

  protected mudarTipo(tipo: string): void {
    this.filtro.update((f) => ({ ...f, tipo: tipo as TipoRecurso | '' }));
    this.pagina.set(1);
  }

  protected mudarRecurso(recursoId: string): void {
    this.filtro.update((f) => ({ ...f, recursoId: recursoId ? Number(recursoId) : null }));
    this.pagina.set(1);
  }

  protected mudarSoMinhas(ligado: boolean): void {
    this.soMinhas.set(ligado);
    this.pagina.set(1);
  }

  protected limparFiltros(): void {
    this.filtro.set(FILTRO_VAZIO);
    this.soMinhas.set(false);
    this.pagina.set(1);
  }

  protected cancelar(reserva: Reserva): void {
    if (!confirm(`Cancelar a reserva de "${reserva.recursoNome}" para ${reserva.usuarioNome}?`)) {
      return;
    }
    this.erroAcao.set(null);
    this.servico.cancelar(reserva.id).subscribe({
      // recarrega o painel também, porque reserva cancelada deixa de contar
      next: () => {
        this.reservas.reload();
        this.maisUsados.reload();
      },
      error: (erro) => this.erroAcao.set(mensagemDeErro(erro)),
    });
  }
    protected excluir(reserva: Reserva): void {
    if (
      !confirm(
        `Excluir de vez a reserva de "${reserva.recursoNome}" para ${reserva.usuarioNome}?\n` +
          'Ela some do histórico e do relatório, e não dá para desfazer.',
      )
    ) {
      return;
    }
    this.erroAcao.set(null);
    this.servico.excluir(reserva.id).subscribe({
      next: () => {
        this.reservas.reload();
        this.maisUsados.reload();
      },
      error: (erro) => this.erroAcao.set(mensagemDeErro(erro)),
    });
  }
}