import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AutenticacaoServico } from './servicos/autenticacao-servico';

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

  protected sair(): void {
    this.autenticacao.sair().subscribe({
      complete: () => this.router.navigate(['/entrar']),
      error: () => this.router.navigate(['/entrar']),
    });
  }
}
