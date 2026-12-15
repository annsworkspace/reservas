import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core'; // NOVO: computed
import { RouterLink } from '@angular/router';
import { Reserva, StatusReserva, TipoRecurso } from '../../modelos/modelos';
import { AutenticacaoServico } from '../../servicos/autenticacao-servico';
import { mensagemDeErro } from '../../servicos/erros';
import { RecursoServico } from '../../servicos/recurso-servico';
import { RelatorioServico } from '../../servicos/relatorio-servico'; // NOVO
import { FiltroReservas, ReservaServico } from '../../servicos/reserva-servico';

const FILTRO_VAZIO: FiltroReservas = { data: '', status: '', recursoId: null, tipo: '' };

// NOVO: mês atual no formato que o RelatorioServico espera: "2026-12"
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

  // NOVO: painel "mais usados", mesmo endpoint da página de relatório, fixo no mês atual
  protected readonly maisUsados = inject(RelatorioServico).maisUtilizados(signal(mesAtual()));

  // NOVO: o ranking traz todos os recursos (até os com 0); o painel mostra só os 3 primeiros usados
  protected readonly top3 = computed(() =>
    this.maisUsados.value().filter((item) => item.totalReservas > 0).slice(0, 3),
  );

  protected mudarData(data: string): void {
    this.filtro.update((f) => ({ ...f, data }));
  }

  protected mudarStatus(status: string): void {
    this.filtro.update((f) => ({ ...f, status: status as StatusReserva | '' }));
  }

  protected mudarTipo(tipo: string): void {
    this.filtro.update((f) => ({ ...f, tipo: tipo as TipoRecurso | '' }));
  }

  protected mudarRecurso(recursoId: string): void {
    this.filtro.update((f) => ({ ...f, recursoId: recursoId ? Number(recursoId) : null }));
  }

  protected limparFiltros(): void {
    this.filtro.set(FILTRO_VAZIO);
    this.soMinhas.set(false);
  }

  protected cancelar(reserva: Reserva): void {
    if (!confirm(`Cancelar a reserva de "${reserva.recursoNome}" para ${reserva.usuarioNome}?`)) {
      return;
    }
    this.erroAcao.set(null);
    this.servico.cancelar(reserva.id).subscribe({
      // NOVO: recarrega o painel também, porque reserva cancelada deixa de contar
      next: () => {
        this.reservas.reload();
        this.maisUsados.reload();
      },
      error: (erro) => this.erroAcao.set(mensagemDeErro(erro)),
    });
  }
}