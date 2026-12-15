# Reservas

Sistema de reserva de salas e equipamentos: API em Spring Boot 4 + PostgreSQL e front-end em Angular.

## Estrutura

- `backend/`: API REST em Java 21
  - `controlador/`: endpoints HTTP (`/api/recursos`, `/api/reservas`, `/api/usuarios`, `/api/relatorios`)
  - `servico/`: regras de negócio (conflito de horário, recurso inativo, relatório mensal)
  - `repositorio/`: consultas ao banco
  - `entidade/`: tabelas mapeadas pelo JPA
  - `dto/`: corpos de requisição e de resposta
  - `excecao/`: erros da aplicação e o tratador global (respostas `{"erro": "..."}`)
  - `configuracao/`: CORS para o app Angular em `localhost:4200`
- `database/`: `schema.sql` (cria as tabelas) e `seed.sql` (dados de exemplo)
- `frontend/`: app Angular
  - `paginas/`: telas (reservas, nova reserva, recursos, formulário de recurso, relatório)
  - `servicos/`: chamadas HTTP para a API
  - `modelos/`: interfaces TypeScript que espelham os DTOs do backend
- `bruno/`: coleção de testes da API para o [Bruno](https://www.usebruno.com/)

## Como rodar

1. Crie o banco `reserva_recursos_db` no PostgreSQL e rode `database/schema.sql` e depois `database/seed.sql`.
2. Defina a senha do banco e suba a API:

   ```powershell
   $env:DB_PASSWORD = "sua-senha"
   cd backend
   .\mvnw spring-boot:run
   ```

3. A documentação interativa fica em http://localhost:8080/swagger-ui.html

## Testes

```powershell
cd backend
.\mvnw test
```

Os testes usam um banco H2 em memória, então não precisam do PostgreSQL.


4. Em outro terminal, suba o front-end (precisa do Node.js instalado):

   ```powershell
   cd frontend
   npm install
   npm start
   ```

   O app abre em http://localhost:4200 e chama a API em `http://localhost:8080/api` (configurado em `frontend/src/app/configuracao.ts`).

   ## Testes da API no Bruno

Abra a pasta `bruno/` no Bruno, escolha o ambiente `local` e rode a coleção com a API no ar.
As pastas cobrem o fluxo nominal, conflito de horário (409), cancelamento e reagendamento, e validação (400).