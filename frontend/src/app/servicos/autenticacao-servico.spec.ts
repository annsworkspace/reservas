import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { URL_API } from '../configuracao';
import { Usuario } from '../modelos/modelos';
import { AutenticacaoServico } from './autenticacao-servico';

const ANA: Usuario = { id: 1, nome: 'Ana Souza', email: 'ana.souza@empresa.com', departamento: 'TI' };

describe('AutenticacaoServico', () => {
  let servico: AutenticacaoServico;
  let backendFalso: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    servico = TestBed.inject(AutenticacaoServico);
    backendFalso = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    backendFalso.verify();
  });

  it('entrar guarda quem logou', () => {
    servico.entrar('ana.souza@empresa.com', 'senha123').subscribe();

    const requisicao = backendFalso.expectOne(`${URL_API}/autenticacao/entrar`);
    expect(requisicao.request.body).toEqual({ email: 'ana.souza@empresa.com', senha: 'senha123' });
    requisicao.flush(ANA);

    expect(servico.logado()).toBe(true);
    expect(servico.usuarioAtual()?.nome).toBe('Ana Souza');
  });

  it('senha errada não loga ninguém', () => {
    servico.entrar('ana.souza@empresa.com', 'errada').subscribe({ error: () => {} });

    backendFalso
      .expectOne(`${URL_API}/autenticacao/entrar`)
      .flush({ erro: 'E-mail ou senha inválidos' }, { status: 401, statusText: 'Unauthorized' });

    expect(servico.logado()).toBe(false);
  });

  it('cadastrar cria a conta e já entra', () => {
    const conta = { nome: 'Ana Souza', email: 'ana.souza@empresa.com', departamento: 'TI', senha: 'senha123' };
    servico.cadastrar(conta).subscribe();

    backendFalso.expectOne(`${URL_API}/autenticacao/cadastro`).flush(ANA);
    backendFalso.expectOne(`${URL_API}/autenticacao/entrar`).flush(ANA);

    expect(servico.usuarioAtual()).toEqual(ANA);
  });

  it('sair esquece o usuário', () => {
    servico.entrar('ana.souza@empresa.com', 'senha123').subscribe();
    backendFalso.expectOne(`${URL_API}/autenticacao/entrar`).flush(ANA);

    servico.sair().subscribe();
    backendFalso.expectOne(`${URL_API}/autenticacao/sair`).flush(null);

    expect(servico.logado()).toBe(false);
  });
});
