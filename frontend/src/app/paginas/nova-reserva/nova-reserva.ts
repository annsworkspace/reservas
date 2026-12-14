import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { mensagemDeErro } from '../../servicos/erros';
import { RecursoServico } from '../../servicos/recurso-servico';
import { ReservaServico } from '../../servicos/reserva-servico';
import { UsuarioServico } from '../../servicos/usuario-servico';

// Data e hora de agora no formato do <input type="datetime-local">: "2026-12-15T09:30"
function agoraLocal(): string {
  const agora = new Date();
  agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
  return agora.toISOString().slice(0, 16);
}

// Mesma regra do @Future do backend
function noFuturo(controle: AbstractControl<string>): ValidationErrors | null {
  if (!controle.value) {
    return null;
  }
  return controle.value > agoraLocal() ? null : { passado: true };
}

// Mesma regra do isPeriodoValido() do backend
function fimDepoisDoInicio(grupo: AbstractControl): ValidationErrors | null {
  const inicio: string = grupo.get('dataInicio')?.value;
  const fim: string = grupo.get('dataFim')?.value;
  if (!inicio || !fim) {
    return null;
  }
  return fim > inicio ? null : { fimAntesDoInicio: true };
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-nova-reserva',
  styleUrl: './nova-reserva.css',
  templateUrl: './nova-reserva.html',
})
export class NovaReserva {
  private readonly reservaServico = inject(ReservaServico);
  private readonly router = inject(Router);

  // Só recursos ativos podem ser reservados
  protected readonly recursos = inject(RecursoServico).listar(
    signal({ tipo: '', incluirInativos: false }),
  );
  protected readonly usuarios = inject(UsuarioServico).listar();

  protected readonly minimo = agoraLocal();
  protected readonly salvando = signal(false);
  protected readonly erroEnvio = signal<string | null>(null);

  protected readonly formulario = inject(NonNullableFormBuilder).group(
    {
      recursoId: ['', Validators.required],
      usuarioId: ['', Validators.required],
      dataInicio: ['', [Validators.required, noFuturo]],
      dataFim: ['', Validators.required],
      observacao: ['', Validators.maxLength(255)],
    },
    { validators: fimDepoisDoInicio },
  );

  // Mostra o erro só depois que a pessoa mexeu no campo (ou tentou salvar)
  protected mostrarErro(campo: keyof typeof this.formulario.controls, erro: string): boolean {
    const controle = this.formulario.controls[campo];
    return controle.touched && controle.hasError(erro);
  }

  protected mostrarErroPeriodo(): boolean {
    return this.formulario.controls.dataFim.touched && this.formulario.hasError('fimAntesDoInicio');
  }

  protected salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    const valores = this.formulario.getRawValue();
    this.salvando.set(true);
    this.erroEnvio.set(null);

    this.reservaServico
      .criar({
        recursoId: Number(valores.recursoId),
        usuarioId: Number(valores.usuarioId),
        // O backend espera LocalDateTime com segundos: "2026-12-15T09:30:00"
        dataInicio: `${valores.dataInicio}:00`,
        dataFim: `${valores.dataFim}:00`,
        observacao: valores.observacao.trim() || null,
      })
      .subscribe({
        next: () => this.router.navigate(['/reservas']),
        error: (erro) => {
          this.erroEnvio.set(mensagemDeErro(erro));
          this.salvando.set(false);
        },
      });
  }
}