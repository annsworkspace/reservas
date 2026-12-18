import { HttpClient } from '@angular/common/http';
import { computed, inject, Service, signal } from '@angular/core';
import { finalize, firstValueFrom, Observable, switchMap, tap } from 'rxjs';
import { URL_API } from '../configuracao';
import { RequisicaoCadastro, Usuario } from '../modelos/modelos';

// Guarda quem está logado. O "login" de verdade é o cookie de sessão que o backend devolve
@Service()
export class AutenticacaoServico {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/autenticacao`;

  private readonly usuario = signal<Usuario | null>(null);
  readonly usuarioAtual = this.usuario.asReadonly();
  readonly logado = computed(() => this.usuario() !== null);

  // Roda quando o app abre: se o cookie de sessão ainda vale, a pessoa já entra logada
  async carregarUsuarioAtual(): Promise<void> {
    try {
      this.usuario.set(await firstValueFrom(this.http.get<Usuario>(`${this.url}/eu`)));
    } catch {
      this.usuario.set(null);
    }
  }

  entrar(email: string, senha: string): Observable<Usuario> {
    return this.http
      .post<Usuario>(`${this.url}/entrar`, { email, senha })
      .pipe(tap((usuario) => this.usuario.set(usuario)));
  }

  // Cria a conta e já faz login com ela
  cadastrar(requisicao: RequisicaoCadastro): Observable<Usuario> {
    return this.http
      .post<Usuario>(`${this.url}/cadastro`, requisicao)
      .pipe(switchMap(() => this.entrar(requisicao.email, requisicao.senha)));
  }

  sair(): Observable<void> {
    return this.http.post<void>(`${this.url}/sair`, null).pipe(finalize(() => this.usuario.set(null)));
  }

  // Usado quando a API responde 401 (sessão expirou)
  esquecer(): void {
    this.usuario.set(null);
  }
}
