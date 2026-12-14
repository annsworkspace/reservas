import { HttpClient, httpResource } from '@angular/common/http';
import { inject, Service, Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { URL_API } from '../configuracao';
import { Recurso, RequisicaoRecurso, TipoRecurso } from '../modelos/modelos';

export interface FiltroRecursos {
  tipo: TipoRecurso | '';
  incluirInativos: boolean;
}

@Service()
export class RecursoServico {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/recursos`;

  // Recarrega sozinho sempre que o filtro muda
  listar(filtro: Signal<FiltroRecursos>) {
    return httpResource<Recurso[]>(
      () => {
        const { tipo, incluirInativos } = filtro();
        const params: Record<string, string> = { incluirInativos: String(incluirInativos) };
        if (tipo) {
          params['tipo'] = tipo;
        }
        return { url: this.url, params };
      },
      { defaultValue: [] },
    );
  }

  buscar(id: number): Observable<Recurso> {
    return this.http.get<Recurso>(`${this.url}/${id}`);
  }

  criar(requisicao: RequisicaoRecurso): Observable<Recurso> {
    return this.http.post<Recurso>(this.url, requisicao);
  }

  atualizar(id: number, requisicao: RequisicaoRecurso): Observable<Recurso> {
    return this.http.put<Recurso>(`${this.url}/${id}`, requisicao);
  }

  // No backend o DELETE só marca o recurso como inativo
  desativar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}