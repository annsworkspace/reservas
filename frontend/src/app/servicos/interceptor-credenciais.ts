import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { URL_API } from '../configuracao';
import { AutenticacaoServico } from './autenticacao-servico';

// Passa por TODA requisição HTTP do app antes de ela sair
export const interceptorCredenciais: HttpInterceptorFn = (requisicao, proximo) => {
  if (!requisicao.url.startsWith(URL_API)) {
    return proximo(requisicao);
  }
  const autenticacao = inject(AutenticacaoServico);
  const router = inject(Router);

  // withCredentials: manda o cookie de sessão junto (a API está em outra porta, a 8080)
  return proximo(requisicao.clone({ withCredentials: true })).pipe(
    catchError((erro) => {
      // 401 fora das telas de login = sessão expirou: volta para a tela de entrar
      const chamadaDeLogin = requisicao.url.startsWith(`${URL_API}/autenticacao`);
      if (erro instanceof HttpErrorResponse && erro.status === 401 && !chamadaDeLogin) {
        autenticacao.esquecer();
        router.navigate(['/entrar']);
      }
      return throwError(() => erro);
    }),
  );
};
