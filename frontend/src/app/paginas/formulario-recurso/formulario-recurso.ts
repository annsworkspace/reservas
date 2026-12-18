import { Component, inject, input, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { Recurso, RequisicaoRecurso, TipoRecurso } from '../../modelos/modelos';
import { mensagemDeErro } from '../../services/erros';
import { RecursoServico } from '../../services/recurso-servico';

// Capacidade é opcional, mas se vier tem que ser número inteiro (o backend usa Integer)
function inteiro(controle: AbstractControl<number | null>): ValidationErrors | null {
  const valor = controle.value;
  if (valor === null) {
    return null;
  }
  return Number.isInteger(valor) ? null : { inteiro: true };
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-formulario-recurso',
  styleUrl: './formulario-recurso.css',
  templateUrl: './formulario-recurso.html',
})
export class FormularioRecurso implements OnInit {
  private readonly servico = inject(RecursoServico);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  // Vem da rota "recursos/:id/editar"; em "recursos/novo" fica vazio
  readonly id = input<string>();

  protected readonly carregando = signal(false);
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly recursoInativo = signal(false);

  protected readonly formulario = this.fb.group({
    nome: ['', [Validators.required, Validators.maxLength(100)]],
    tipo: this.fb.control<TipoRecurso>('SALA', Validators.required),
    capacidade: this.fb.control<number | null>(null, [Validators.min(1), inteiro]),
  });

  protected get editando(): boolean {
    return !!this.id();
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      return;
    }
    this.carregando.set(true);
    this.servico.buscar(Number(id)).subscribe({
      next: (recurso) => this.preencher(recurso),
      error: (erro) => {
        this.erro.set(mensagemDeErro(erro));
        this.carregando.set(false);
      },
    });
  }

  private preencher(recurso: Recurso): void {
    this.formulario.setValue({
      nome: recurso.nome,
      tipo: recurso.tipo,
      capacidade: recurso.capacidade,
    });
    this.recursoInativo.set(!recurso.ativo);
    this.carregando.set(false);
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

    const valores = this.formulario.getRawValue();
    const requisicao: RequisicaoRecurso = {
      nome: valores.nome.trim(),
      tipo: valores.tipo,
      capacidade: valores.capacidade,
    };

    // Mesmo formulário para criar e editar: só muda a chamada
    const id = this.id();
    const envio: Observable<Recurso> = id
      ? this.servico.atualizar(Number(id), requisicao)
      : this.servico.criar(requisicao);

    this.salvando.set(true);
    this.erro.set(null);
    envio.subscribe({
      next: () => this.router.navigate(['/recursos']),
      error: (erro) => {
        this.erro.set(mensagemDeErro(erro));
        this.salvando.set(false);
      },
    });
  }
}