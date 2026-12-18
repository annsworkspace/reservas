import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AutenticacaoServico } from '../../services/autenticacao-servico';
import { mensagemDeErro } from '../../services/erros';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-cadastro',
  // Mesmo visual da tela de entrar
  styleUrl: '../entrar/entrar.css',
  templateUrl: './cadastro.html',
})

export class Cadastro {
  private readonly autenticacao = inject(AutenticacaoServico);
  private readonly router = inject(Router);

  protected readonly enviando = signal(false);
  protected readonly erro = signal<string | null>(null);

  // Mesmas regras do RequisicaoCadastro do backend
  protected readonly formulario = inject(NonNullableFormBuilder).group({
    nome: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    departamento: ['', [Validators.required, Validators.maxLength(80)]],
    senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected mostrarErro(campo: keyof typeof this.formulario.controls, erro: string): boolean {
    const controle = this.formulario.controls[campo];
    return controle.touched && controle.hasError(erro);
  }

  protected cadastrar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    // Cria a conta e já entra com ela
    this.autenticacao.cadastrar(this.formulario.getRawValue()).subscribe({
      next: () => this.router.navigate(['/reservas']),
      error: (erro) => {
        this.erro.set(mensagemDeErro(erro));
        this.enviando.set(false);
      },
    });
  }
}
