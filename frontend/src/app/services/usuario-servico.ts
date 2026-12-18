import { HttpClient, httpResource } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { URL_API } from '../configuracao';
import { RequisicaoUsuario, Usuario } from '../modelos/modelos';

// Só funciona para administrador (o backend responde 403 para os outros)
@Service()
export class UsuarioServico {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/usuarios`;

  listar() {
    return httpResource<Usuario[]>(() => this.url, { defaultValue: [] });
  }

  buscar(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.url}/${id}`);
  }

  atualizar(id: number, requisicao: RequisicaoUsuario): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.url}/${id}`, requisicao);
  }
}

