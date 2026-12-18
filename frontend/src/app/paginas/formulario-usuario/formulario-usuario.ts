import { Component, inject, input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AutenticacaoServico } from '../../services/autenticacao-servico';
import { mensagemDeErro } from '../../services/erros';
import { UsuarioServico } from '../../services/usuario-servico';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-formulario-usuario',
  styleUrl: './formulario-usuario.css',
  templateUrl: './formulario-usuario.html',
})
export class FormularioUsuario implements OnInit {
  private readonly servico = inject(UsuarioServico);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly eu = inject(AutenticacaoServico).usuarioAtual;

  // Vem da rota "usuarios/:id/editar"
  readonly id = input.required<string>();

  protected readonly carregando = signal(true);
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  // Editando a própria conta: e-mail e perfil ficam travados (o backend também bloqueia)
  protected readonly ehVoceMesmo = signal(false);

  protected readonly formulario = this.fb.group({
    nome: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    departamento: ['', [Validators.required, Validators.maxLength(80)]],
    administrador: [false],
  });

  ngOnInit(): void {
    this.servico.buscar(Number(this.id())).subscribe({
      next: (u) => {
        this.formulario.setValue({
          nome: u.nome,
          email: u.email,
          departamento: u.departamento,
          administrador: u.administrador,
        });
        if (u.id === this.eu()?.id) {
          this.ehVoceMesmo.set(true);
          this.formulario.controls.email.disable();
          this.formulario.controls.administrador.disable();
        }
        this.carregando.set(false);
      },
      error: (erro) => {
        this.erro.set(mensagemDeErro(erro));
        this.carregando.set(false);
      },
    });
  }

  protected mostrarErro(campo: keyof typeof this.formulario.controls, erro: string): boolean {
    const controle = this.formulario.controls[campo];
    return controle.touched && controle.hasError(erro);
  }

  protected salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    // getRawValue() inclui os campos travados (disable), que o backend também precisa receber
    const valores = this.formulario.getRawValue();
    this.salvando.set(true);
    this.erro.set(null);
    this.servico
      .atualizar(Number(this.id()), {
        nome: valores.nome.trim(),
        email: valores.email.trim().toLowerCase(),
        departamento: valores.departamento.trim(),
        administrador: valores.administrador,
      })
      .subscribe({
        next: () => this.router.navigate(['/usuarios']),
        error: (erro) => {
          this.erro.set(mensagemDeErro(erro));
          this.salvando.set(false);
        },
      });
  }
}