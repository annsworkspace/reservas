import { httpResource } from '@angular/common/http';
import { Service } from '@angular/core';
import { URL_API } from '../configuracao';
import { Usuario } from '../modelos/modelos';

@Service()
export class UsuarioServico {
  private readonly url = `${URL_API}/usuarios`;

  listar() {
    return httpResource<Usuario[]>(() => this.url, { defaultValue: [] });
  }
}