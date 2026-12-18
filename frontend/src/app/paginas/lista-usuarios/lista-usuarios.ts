import { Component, inject } from '@angular/core';
import { mensagemDeErro } from '../../services/erros';
import { UsuarioServico } from '../../services/usuario-servico';

@Component({
  selector: 'app-lista-usuarios',
  styleUrl: './lista-usuarios.css',
  templateUrl: './lista-usuarios.html',
})
export class ListaUsuarios {
  protected readonly usuarios = inject(UsuarioServico).listar();
  protected readonly mensagemDeErro = mensagemDeErro;

}