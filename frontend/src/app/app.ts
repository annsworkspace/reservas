import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AutenticacaoServico } from './services/autenticacao-servico';
import { CabecalhoServico } from './services/cabecalho-servico';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly autenticacao = inject(AutenticacaoServico);
  private readonly router = inject(Router);

  protected readonly usuario = this.autenticacao.usuarioAtual;
  // Tema do cabeçalho escolhido pela página atual ('padrao' ou 'laranja')
  protected readonly temaCabecalho = inject(CabecalhoServico).tema;

  protected sair(): void {
    this.autenticacao.sair().subscribe({
      complete: () => this.router.navigate(['/entrar']),
      error: () => this.router.navigate(['/entrar']),
    });
  }
}
