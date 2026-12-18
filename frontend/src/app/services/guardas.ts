import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AutenticacaoServico } from './autenticacao-servico';

// Páginas do sistema: sem login, manda para /entrar
export const exigeLogin: CanActivateFn = () =>
  inject(AutenticacaoServico).logado() || inject(Router).createUrlTree(['/entrar']);

// Telas de entrar e criar conta: quem já está logado vai direto para /reservas
export const soDeslogado: CanActivateFn = () =>
  !inject(AutenticacaoServico).logado() || inject(Router).createUrlTree(['/reservas']);

// Páginas só de administrador: quem não é admin volta para /recursos
export const exigeAdmin: CanActivateFn = () =>
  !!inject(AutenticacaoServico).usuarioAtual()?.administrador || inject(Router).createUrlTree(['/recursos']);