import { HttpErrorResponse } from '@angular/common/http';
import { mensagemDeErro } from './erros';

describe('mensagemDeErro', () => {
  it('avisa quando a API não respondeu (status 0)', () => {
    const erro = new HttpErrorResponse({ status: 0 });
    expect(mensagemDeErro(erro)).toBe('Não foi possível carregar');
  });

  it('usa o campo "erro" das respostas de conflito e regra de negócio', () => {
    const erro = new HttpErrorResponse({
      status: 409, // web development error
      error: { erro: "Recurso 'Sala A' já está reservado nesse período" },
    });
    expect(mensagemDeErro(erro)).toBe("Recurso 'Sala A' já está reservado nesse período");
  });

  it('junta as mensagens de validação do @Valid', () => {
    const erro = new HttpErrorResponse({
      status: 400,
      error: { dataInicio: 'deve ser uma data futura', observacao: 'tamanho máximo é 255' },
    });
    expect(mensagemDeErro(erro)).toBe('deve ser uma data futura. tamanho máximo é 255');
  });

  it('usa a mensagem genérica para qualquer outro erro', () => {
    expect(mensagemDeErro(new HttpErrorResponse({ status: 500 }))).toBe('Erro inesperado. Tente de novo.');
    expect(mensagemDeErro(new Error('qualquer coisa'))).toBe('Erro inesperado. Tente de novo.');
  });
});