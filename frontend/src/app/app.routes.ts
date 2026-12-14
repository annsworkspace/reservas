import { Routes } from '@angular/router';
import { ListaRecursos } from './paginas/lista-recursos/lista-recursos';
import { ListaReservas } from './paginas/lista-reservas/lista-reservas';
import { NovaReserva } from './paginas/nova-reserva/nova-reserva';

export const routes: Routes = [
  { path: '', redirectTo: 'reservas', pathMatch: 'full' },
  { path: 'reservas', component: ListaReservas, title: 'Reservas' },
  { path: 'reservas/nova', component: NovaReserva, title: 'Nova reserva' },
  { path: 'recursos', component: ListaRecursos, title: 'Recursos' },
  { path: '**', redirectTo: 'reservas' },
];