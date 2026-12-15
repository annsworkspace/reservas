import { provideHttpClient, withFetch, withInterceptors } from '@angular/common/http';
import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { AutenticacaoServico } from './servicos/autenticacao-servico';
import { interceptorCredenciais } from './servicos/interceptor-credenciais';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // withComponentInputBinding: o ":id" da rota chega no componente como input()
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(withFetch(), withInterceptors([interceptorCredenciais])),
    // Antes da primeira tela: pergunta à API se já existe alguém logado
    provideAppInitializer(() => inject(AutenticacaoServico).carregarUsuarioAtual()),
  ],
};
