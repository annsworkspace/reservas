import { HttpErrorResponse } from '@angular/common/http';

// O backend responde erros como {"erro": "..."}; aqui viram uma frase para a tela
export function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) {
      return 'Não foi possível carregar'; // api wasnt returned 
    }
    if (erro.error?.erro) {
      return erro.error.erro;
    }
  }
  return 'Erro inesperado. Tente de novo.';
}