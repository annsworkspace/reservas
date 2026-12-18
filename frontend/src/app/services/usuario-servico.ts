import { httpResource } from '@angular/common/http';
import { Service } from '@angular/core';
import { URL_API } from '../configuracao';
import { Usuario } from '../modelos/modelos';

@Service()
export class UsuarioServico {
  // Só funciona para administrador (o backend responde 403 para os outros)
  listar() {
    return httpResource<Usuario[]>(() => `${URL_API}/usuarios`, { defaultValue: [] });
  }
}