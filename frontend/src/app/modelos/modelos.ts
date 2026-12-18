// Tipos que espelham os DTOs do backend (pacote dto)

export type TipoRecurso = 'SALA' | 'EQUIPAMENTO';

export type StatusReserva = 'CONFIRMADA' | 'CANCELADA';

export interface Recurso {
  id: number;
  nome: string;
  tipo: TipoRecurso;
  capacidade: number | null;
  ativo: boolean;
}

export interface RequisicaoRecurso {
  nome: string;
  tipo: TipoRecurso;
  capacidade: number | null;
}

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  departamento: string;
  administrador: boolean;
}

export interface Reserva {
  id: number;
  recursoId: number;
  recursoNome: string;
  recursoTipo: TipoRecurso;
  usuarioId: number;
  usuarioNome: string;
  usuarioDepartamento: string;
  dataInicio: string; // "2026-12-15T09:00:00"
  dataFim: string;
  observacao: string | null;
  status: StatusReserva;
}

export interface RequisicaoCadastro {
  nome: string;
  email: string;
  departamento: string;
  senha: string;
}

// Não tem usuarioId: quem reserva é sempre quem está logado
export interface RequisicaoReserva {
  recursoId: number;
  dataInicio: string;
  dataFim: string;
  observacao: string | null;
}

export interface UsoRecurso {
  recursoId: number;
  recursoNome: string;
  tipo: TipoRecurso;
  totalReservas: number;
}

export interface RequisicaoUsuario {
  nome: string;
  email: string;
  departamento: string;
  administrador: boolean;
}