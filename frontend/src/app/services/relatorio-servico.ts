import { httpResource } from '@angular/common/http';
import { Service, Signal } from '@angular/core';
import { URL_API } from '../configuracao';
import { UsoRecurso } from '../modelos/modelos';

@Service()
export class RelatorioServico {
  private readonly url = `${URL_API}/relatorios`;

  // mesAno no formato do <input type="month">: "2026-12"
  maisUtilizados(mesAno: Signal<string>) {
    return httpResource<UsoRecurso[]>(
      () => {
        const [ano, mes] = mesAno().split('-');
        return { url: `${this.url}/mais-utilizados`, params: { mes, ano } };
      },
      { defaultValue: [] },
    );
  }
}