import { Component, DestroyRef, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Recurso, TipoRecurso } from '../../modelos/modelos';
import { AutenticacaoServico } from '../../services/autenticacao-servico';
import { CabecalhoServico } from '../../services/cabecalho-servico';
import { mensagemDeErro } from '../../services/erros';
import { FiltroRecursos, RecursoServico } from '../../services/recurso-servico';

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
  // Só administrador vê o botão Desativar
  protected readonly usuario = inject(AutenticacaoServico).usuarioAtual;
  protected readonly mensagemDeErro = mensagemDeErro;

  constructor() {
    // Nesta página o cabeçalho usa o banner laranja; ao sair, volta ao padrão
    const cabecalho = inject(CabecalhoServico);
    cabecalho.tema.set('laranja');
    inject(DestroyRef).onDestroy(() => cabecalho.tema.set('padrao'));
  }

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