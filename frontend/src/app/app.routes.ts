import { Routes } from '@angular/router';
import { Cadastro } from './paginas/cadastro/cadastro';
import { Entrar } from './paginas/entrar/entrar';
import { FormularioRecurso } from './paginas/formulario-recurso/formulario-recurso';
import { ListaRecursos } from './paginas/lista-recursos/lista-recursos';
import { ListaReservas } from './paginas/lista-reservas/lista-reservas';
import { NovaReserva } from './paginas/nova-reserva/nova-reserva';
import { Painel } from './paginas/painel/painel';
import { RelatorioMensal } from './paginas/relatorio-mensal/relatorio-mensal';
import { exigeAdmin, exigeLogin, soDeslogado } from './services/guardas';
import { ListaUsuarios } from './paginas/lista-usuarios/lista-usuarios';
import { FormularioUsuario } from './paginas/formulario-usuario/formulario-usuario';

export const routes: Routes = [
  { path: 'entrar', component: Entrar, title: 'Entrar', canActivate: [soDeslogado] },
  { path: 'cadastro', component: Cadastro, title: 'Criar conta', canActivate: [soDeslogado] },
  {
    // Todas as páginas daqui de dentro exigem login
    path: '',
    canActivateChild: [exigeLogin],
    children: [
      { path: '', redirectTo: 'reservas', pathMatch: 'full' },
      { path: 'painel', component: Painel, title: 'Meu painel' },
      { path: 'reservas', component: ListaReservas, title: 'Reservas' },
      { path: 'reservas/nova', component: NovaReserva, title: 'Nova reserva' },
      { path: 'recursos', component: ListaRecursos, title: 'Recursos' },
      { path: 'recursos/novo', component: FormularioRecurso, title: 'Novo recurso' },
      {
        // Editar recurso: só administrador
        path: 'recursos/:id/editar',
        component: FormularioRecurso,
        title: 'Editar recurso',
        canActivate: [exigeAdmin],
      },
      { path: 'relatorio', component: RelatorioMensal, title: 'Relatório mensal' },
      { path: 'usuarios', component: ListaUsuarios, title: 'Usuários', canActivate: [exigeAdmin] },
            { path: 'usuarios/:id/editar', component: FormularioUsuario, title: 'Editar usuário', canActivate: [exigeAdmin] },
    ],
  },
  { path: '**', redirectTo: 'reservas' },
];