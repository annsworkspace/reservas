import { HttpErrorResponse } from '@angular/common/http';

// O backend responde erros de dois jeitos:
// - {"erro": "..."} para conflito, regra de negócio, não encontrado
// - {"campo": "mensagem", ...} quando a validação (@Valid) falha
export function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) {
      return 'Não foi possível carregar'; // api wasnt returned
    }
    if (erro.error?.erro) {
      return erro.error.erro;
    }
    if (erro.status === 400 && erro.error && typeof erro.error === 'object') {
      return Object.values(erro.error).join('. ');
    }
  }
  return 'Erro inesperado. Tente de novo.';
}