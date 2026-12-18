import { HttpClient, httpResource } from '@angular/common/http';
import { inject, Service, Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { URL_API } from '../configuracao';
import { RequisicaoReserva, Reserva, StatusReserva, TipoRecurso } from '../modelos/modelos';

export interface FiltroReservas {
  data: string; // "2026-12-15" ou vazio
  status: StatusReserva | '';
  recursoId: number | null;
  tipo: TipoRecurso | '';
}

@Service()
export class ReservaServico {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/reservas`;

  // Recarrega sozinho sempre que o filtro muda; só manda os filtros preenchidos
  listar(filtro: Signal<FiltroReservas>) {
    return httpResource<Reserva[]>(
      () => {
        const { data, status, recursoId, tipo } = filtro();
        const params: Record<string, string> = {};
        if (data) {
          params['data'] = data;
        }
        if (status) {
          params['status'] = status;
        }
        if (recursoId !== null) {
          params['recursoId'] = String(recursoId);
        }
        if (tipo) {
          params['tipo'] = tipo;
        }
        return { url: this.url, params };
      },
      { defaultValue: [] },
    );
  }

  buscar(id: number): Observable<Reserva> {
    return this.http.get<Reserva>(`${this.url}/${id}`);
  }

  criar(requisicao: RequisicaoReserva): Observable<Reserva> {
    return this.http.post<Reserva>(this.url, requisicao);
  }

  cancelar(id: number): Observable<Reserva> {
    return this.http.patch<Reserva>(`${this.url}/${id}/cancelar`, null);
  }

    // Exclusão definitiva: só administrador (o backend responde 403 para os outros)
  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}