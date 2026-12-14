import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Recurso, TipoRecurso } from '../../modelos/modelos';
import { mensagemDeErro } from '../../servicos/erros';
import { FiltroRecursos, RecursoServico } from '../../servicos/recurso-servico';

@Component({
  imports: [RouterLink],
  selector: 'app-lista-recursos',
  styleUrl: './lista-recursos.css',
  templateUrl: './lista-recursos.html',
})
export class ListaRecursos {
  private readonly servico = inject(RecursoServico);

  protected readonly filtro = signal<FiltroRecursos>({ tipo: '', incluirInativos: false });
  protected readonly recursos = this.servico.listar(this.filtro);
  protected readonly erroAcao = signal<string | null>(null);
  protected readonly mensagemDeErro = mensagemDeErro;

  protected mudarTipo(tipo: string): void {
    this.filtro.update((f) => ({ ...f, tipo: tipo as TipoRecurso | '' }));
  }

  protected mudarInativos(incluir: boolean): void {
    this.filtro.update((f) => ({ ...f, incluirInativos: incluir }));
  }

  protected desativar(recurso: Recurso): void {
    if (!confirm(`Desativar "${recurso.nome}"? Ele não poderá mais ser reservado.`)) {
      return;
    }
    this.erroAcao.set(null);
    this.servico.desativar(recurso.id).subscribe({
      next: () => this.recursos.reload(),
      error: (erro) => this.erroAcao.set(mensagemDeErro(erro)),
    });
  }
}