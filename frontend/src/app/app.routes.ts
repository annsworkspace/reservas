import { Routes } from '@angular/router';
import { ListaRecursos } from './paginas/lista-recursos/lista-recursos';
import { ListaReservas } from './paginas/lista-reservas/lista-reservas';

export const routes: Routes = [
  { path: '', redirectTo: 'reservas', pathMatch: 'full' },
  { path: 'reservas', component: ListaReservas, title: 'Reservas' },
  { path: 'recursos', component: ListaRecursos, title: 'Recursos' },
  { path: '**', redirectTo: 'reservas' },
];