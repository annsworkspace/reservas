import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { mensagemDeErro } from '../../services/erros';
import { UsuarioServico } from '../../services/usuario-servico';

@Component({
  imports: [RouterLink],
  selector: 'app-lista-usuarios',
  styleUrl: './lista-usuarios.css',
  templateUrl: './lista-usuarios.html',
})
export class ListaUsuarios {
  protected readonly usuarios = inject(UsuarioServico).listar();
  protected readonly mensagemDeErro = mensagemDeErro;
}