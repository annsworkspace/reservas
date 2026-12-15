import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { URL_API } from '../configuracao';
import { Reserva } from '../modelos/modelos';
import { FiltroReservas, ReservaServico } from './reserva-servico';

// Uma reserva de exemplo, como o backend devolveria
const RESERVA: Reserva = {
  id: 7,
  recursoId: 1,
  recursoNome: 'Sala de Reunião 1',
  recursoTipo: 'SALA',
  usuarioId: 2,
  usuarioNome: 'Bruno Lima',
  usuarioDepartamento: 'Financeiro',
  dataInicio: '2026-12-20T09:00:00',
  dataFim: '2026-12-20T10:00:00',
  observacao: null,
  status: 'CONFIRMADA',
};

describe('ReservaServico', () => {
  let servico: ReservaServico;
  let backendFalso: HttpTestingController;

  // Roda antes de cada teste: monta um "mini app" com um backend falso no lugar da API
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    servico = TestBed.inject(ReservaServico);
    backendFalso = TestBed.inject(HttpTestingController);
  });

  // Roda depois de cada teste: falha se sobrou alguma requisição que ninguém conferiu
  afterEach(() => {
    backendFalso.verify();
  });

  it('cancelar faz PATCH em /reservas/{id}/cancelar', () => {
    let resposta: Reserva | undefined;
    servico.cancelar(7).subscribe((r) => (resposta = r));

    const requisicao = backendFalso.expectOne(`${URL_API}/reservas/7/cancelar`);
    expect(requisicao.request.method).toBe('PATCH');

    // flush = o backend falso "responde" com este corpo
    requisicao.flush({ ...RESERVA, status: 'CANCELADA' });
    expect(resposta?.status).toBe('CANCELADA');
  });

  it('criar faz POST com o corpo da requisição', () => {
    const corpo = {
      recursoId: 1,
      usuarioId: 2,
      dataInicio: '2026-12-20T09:00:00',
      dataFim: '2026-12-20T10:00:00',
      observacao: null,
    };
    servico.criar(corpo).subscribe();

    const requisicao = backendFalso.expectOne(`${URL_API}/reservas`);
    expect(requisicao.request.method).toBe('POST');
    expect(requisicao.request.body).toEqual(corpo);
    requisicao.flush(RESERVA);
  });

  it('listar manda só os filtros preenchidos', () => {
    const filtro = signal<FiltroReservas>({ data: '2026-12-20', status: '', recursoId: null, tipo: 'SALA' });
    // httpResource usa inject() por dentro, então precisa ser criado num "contexto de injeção"
    TestBed.runInInjectionContext(() => servico.listar(filtro));
    // tick = deixa o Angular processar os signals; é aí que o httpResource dispara a requisição
    TestBed.tick();

    const requisicao = backendFalso.expectOne((r) => r.url === `${URL_API}/reservas`);
    expect(requisicao.request.params.get('data')).toBe('2026-12-20');
    expect(requisicao.request.params.get('tipo')).toBe('SALA');
    expect(requisicao.request.params.has('status')).toBe(false);
    expect(requisicao.request.params.has('recursoId')).toBe(false);
    requisicao.flush([RESERVA]);
  });

  it('listar refaz a requisição quando o filtro muda', () => {
    const filtro = signal<FiltroReservas>({ data: '', status: '', recursoId: null, tipo: '' });
    TestBed.runInInjectionContext(() => servico.listar(filtro));
    TestBed.tick();
    backendFalso.expectOne(`${URL_API}/reservas`).flush([RESERVA]);

    // Mudou o filtro: o httpResource tem que pedir de novo, agora com status
    filtro.set({ data: '', status: 'CANCELADA', recursoId: null, tipo: '' });
    TestBed.tick();

    const requisicao = backendFalso.expectOne((r) => r.url === `${URL_API}/reservas`);
    expect(requisicao.request.params.get('status')).toBe('CANCELADA');
    requisicao.flush([]);
  });
});