import { Injectable, signal } from '@angular/core';

/** Visual do cabeçalho: o padrão (pato) ou o laranja da coelha (Meu painel e Recursos) */
export type TemaCabecalho = 'padrao' | 'laranja';

/**
 * Deixa cada página escolher o tema do cabeçalho. A página troca o tema
 * ao abrir e volta para o padrão quando é destruída.
 */
@Injectable({ providedIn: 'root' })
export class CabecalhoServico {
  readonly tema = signal<TemaCabecalho>('padrao');
}
