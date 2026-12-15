import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Reserva, StatusReserva, TipoRecurso } from '../../modelos/modelos';
import { mensagemDeErro } from '../../servicos/erros';
import { RecursoServico } from '../../servicos/recurso-servico';
import { FiltroReservas, ReservaServico } from '../../servicos/reserva-servico';


const FILTRO_VAZIO: FiltroReservas = { data: '', status: '', recursoId: null, tipo: '' };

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
  protected readonly mensagemDeErro = mensagemDeErro;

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
  }

  protected cancelar(reserva: Reserva): void {
    if (!confirm(`Cancelar a reserva de "${reserva.recursoNome}" para ${reserva.usuarioNome}?`)) {
      return;
    }
    this.erroAcao.set(null);
    this.servico.cancelar(reserva.id).subscribe({
      next: () => this.reservas.reload(),
      error: (erro) => this.erroAcao.set(mensagemDeErro(erro)),
    });
  }
}