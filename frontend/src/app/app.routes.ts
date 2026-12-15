import { Routes } from '@angular/router';
import { FormularioRecurso } from './paginas/formulario-recurso/formulario-recurso';
import { ListaRecursos } from './paginas/lista-recursos/lista-recursos';
import { ListaReservas } from './paginas/lista-reservas/lista-reservas';
import { NovaReserva } from './paginas/nova-reserva/nova-reserva';
import { RelatorioMensal } from './paginas/relatorio-mensal/relatorio-mensal';

export const routes: Routes = [
  { path: '', redirectTo: 'reservas', pathMatch: 'full' },
  { path: 'reservas', component: ListaReservas, title: 'Reservas' },
  { path: 'reservas/nova', component: NovaReserva, title: 'Nova reserva' },
  { path: 'recursos', component: ListaRecursos, title: 'Recursos' },
  { path: 'recursos/novo', component: FormularioRecurso, title: 'Novo recurso' },
  { path: 'recursos/:id/editar', component: FormularioRecurso, title: 'Editar recurso' },
  { path: 'relatorio', component: RelatorioMensal, title: 'Relatório mensal' },
  { path: '**', redirectTo: 'reservas' },
];