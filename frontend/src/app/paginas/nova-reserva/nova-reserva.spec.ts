import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { URL_API } from '../../configuracao';
import { NovaReserva } from './nova-reserva';

describe('NovaReserva', () => {
  let fixture: ComponentFixture<NovaReserva>;
  let componente: NovaReserva;
  let backendFalso: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [NovaReserva],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    // createComponent monta a tela de verdade (HTML + TS), só que fora do navegador
    fixture = TestBed.createComponent(NovaReserva);
    componente = fixture.componentInstance;
    backendFalso = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    // Ao abrir, a tela pede recursos e usuários para os <select>: o backend falso responde
    backendFalso
      .expectOne((r) => r.url === `${URL_API}/recursos`)
      .flush([{ id: 1, nome: 'Sala de Reunião 1', tipo: 'SALA', capacidade: 8, ativo: true }]);
    backendFalso
      .expectOne(`${URL_API}/usuarios`)
      .flush([{ id: 2, nome: 'Bruno Lima', email: 'bruno.lima@empresa.com', departamento: 'Financeiro' }]);
  });

  // formulario e salvar são "protected": com colchetes o teste consegue acessar
  function formulario() {
    return componente['formulario'];
  }

  // Preenche um formulário válido; cada teste troca só o que interessa
  function preencher(valores: Partial<ReturnType<typeof formulario>['value']>) {
    formulario().patchValue({
      recursoId: '1',
      usuarioId: '2',
      dataInicio: '2099-01-10T09:00',
      dataFim: '2099-01-10T10:00',
      observacao: '',
      ...valores,
    });
  }

  // Atualiza o HTML e devolve todo o texto visível da tela
  function textoDaTela(): string {
    fixture.detectChanges();
    return fixture.nativeElement.textContent;
  }

  it('não envia nada com o formulário vazio e mostra os erros', () => {
    componente['salvar']();

    backendFalso.expectNone(`${URL_API}/reservas`);
    expect(textoDaTela()).toContain('Escolha um recurso.');
    expect(textoDaTela()).toContain('Informe o início.');
  });

  it('recusa fim antes do início', () => {
    preencher({ dataInicio: '2099-01-10T10:00', dataFim: '2099-01-10T09:00' });
    formulario().markAllAsTouched();

    expect(formulario().hasError('fimAntesDoInicio')).toBe(true);
    expect(textoDaTela()).toContain('O fim precisa ser depois do início.');
  });

  it('recusa início no passado', () => {
    preencher({ dataInicio: '2020-01-10T09:00', dataFim: '2020-01-10T10:00' });
    formulario().markAllAsTouched();

    expect(formulario().controls.dataInicio.hasError('passado')).toBe(true);
    expect(textoDaTela()).toContain('O início precisa ser no futuro.');
  });

  it('envia a reserva com segundos nas datas e volta para a lista', () => {
    // spyOn: troca o navigate por um "espião" que só anota como foi chamado
    const router = TestBed.inject(Router);
    const navegar = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    preencher({});

    componente['salvar']();

    const requisicao = backendFalso.expectOne(`${URL_API}/reservas`);
    expect(requisicao.request.body).toEqual({
      recursoId: 1,
      usuarioId: 2,
      dataInicio: '2099-01-10T09:00:00',
      dataFim: '2099-01-10T10:00:00',
      observacao: null,
    });
    requisicao.flush({});
    expect(navegar).toHaveBeenCalledWith(['/reservas']);
  });

  it('mostra a mensagem do backend quando o horário já está ocupado (409)', () => {
    preencher({});
    componente['salvar']();

    // O backend falso responde com erro 409, igual ao TratadorGlobalExcecoes
    backendFalso
      .expectOne(`${URL_API}/reservas`)
      .flush(
        { erro: "Recurso 'Sala de Reunião 1' já está reservado nesse período" },
        { status: 409, statusText: 'Conflict' },
      );

    expect(textoDaTela()).toContain("Recurso 'Sala de Reunião 1' já está reservado nesse período");
  });
});