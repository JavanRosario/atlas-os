# Guia de Uso — Atlas OS

Este guia explica de forma prática como executar o **Atlas OS** localmente e como utilizar cada funcionalidade já disponível na plataforma.

---

## 1. Pré-requisitos

- **Java 25 LTS** (Eclipse Temurin)
- **Node.js 22+** e `npm`
- **PostgreSQL 17** (local ou via Docker)

---

## 2. Como Subir o Projeto Localmente

### 2.1 Banco de Dados
Crie o banco `BD_atlas_os` (schema padrão `atlas_os` ou configurado via `SPRING_DATASOURCE_URL`). As migrations do **Flyway** (`V001` a `V010`) são aplicadas automaticamente na inicialização do backend.

### 2.2 Backend (API REST — porta `8081`)
Configure as variáveis de ambiente (ou use o perfil padrão `development`):

| Variável | Exemplo / Padrão | Descrição |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `development` | Perfis suportados: `development`, `docker`, `production` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/BD_atlas_os` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Senha do banco |
| `ATLAS_JWT_SECRET` | *(chave >= 32 bytes)* | Chave de assinatura dos tokens JWT |

Execute:
```bash
cd atlas-os-backend
./mvnw spring-boot:run
```
- Documentação interativa (OpenAPI 3 / Swagger UI): `http://localhost:8081/swagger-ui.html`

### 2.3 Frontend (React + MUI — porta `5173`)
```bash
cd atlas-os-frontend
npm ci
npm run dev
```
O Vite já possui proxy configurado de `/api` para `http://localhost:8081`. Acesse `http://localhost:5173`.

---

## 3. Perfis de Acesso (RBAC Multi-Tenant)

Cada usuário pertence a uma empresa (tenant) — exceto o `SUPER_ADMIN` — e tem acesso isolado exclusivamente aos dados da própria assistência.

| Perfil | Escopo e Permissões |
| :--- | :--- |
| **`SUPER_ADMIN`** | Gestão global SaaS: cadastrar e administrar empresas (tenants) e criar o gerente inicial de cada assistência. |
| **`GERENTE`** | Administração completa da própria empresa: usuários, clientes, aparelhos, ordens de serviço, estoque e financeiro. |
| **`TECNICO`** | Operação técnica: consultar/editar clientes e aparelhos, gerenciar ordens de serviço, diagnósticos e laudos. |
| **`ATENDENTE`** | Balcão e atendimento: cadastrar clientes e aparelhos, abrir e consultar ordens de serviço. |

---

## 4. Funcionalidades e Fluxo de Uso

### 4.1 Login, Sessão JWT e Alteração de Senha
1. Acesse `/login` e informe seu **E-mail** e **Senha**.
2. A sessão é mantida via **Access Token + Refresh Token JWT** com renovação automática transparente em caso de expiração (`HTTP 401`).
3. Para trocar a própria senha: clique no **Avatar** no canto superior direito → **Alterar Senha** → informe a senha atual e a nova senha (mínimo 8 caracteres).
4. Para redefinição de senha esquecida: utilize os endpoints `/api/v1/auth/esqueci-senha` e `/api/v1/auth/redefinir-senha` (token de uso único com hash SHA-256).

### 4.2 Onboarding de Nova Empresa (SaaS — `SUPER_ADMIN`)
- Endpoint: `POST /api/v1/empresas`
- Cria **atomicamente** a empresa (com CNPJ único, telefone e validade da assinatura) e o usuário **`GERENTE`** inicial com senha criptografada em BCrypt.
- Empresas com assinatura vencida ou inativa recebem `HTTP 403` (`/errors/assinatura-irregular`) automaticamente pelo filtro de segurança.

### 4.3 Gestão de Usuários (`/usuarios`)
- Disponível para **`GERENTE`** e **`SUPER_ADMIN`**.
- Permite **buscar** por nome/e-mail/perfil, **cadastrar** novos usuários (`GERENTE`, `TECNICO`, `ATENDENTE`) e **editar** dados cadastrais com validação de e-mail único e proteção contra escalada de privilégios.

### 4.4 Clientes, Aparelhos e Catálogo de Celulares (`/clientes`)
1. **Clientes**:
   - Use a barra de busca para localizar por **nome, CPF/CNPJ ou telefone** com paginação.
   - Clique em **Novo Cliente** para cadastrar ou no ícone de lápis para editar.
2. **Aparelhos do Cliente**:
   - Na linha do cliente, clique no ícone de **Smartphone (Gerenciar aparelhos)**.
   - Clique em **Novo Aparelho**.
   - No campo **Buscar no catálogo de celulares**, digite o fabricante (ex.: `Apple`, `Samsung`) e selecione o modelo — **Marca** e **Modelo** são preenchidos automaticamente. Caso o aparelho não esteja no catálogo, basta preencher manualmente.
   - Informe IMEI, número de série, cor e observações e clique em **Salvar Aparelho**.

### 4.5 Ordens de Serviço (API v1 — Emissão e Consulta CQRS)
- **Emitir OS (`POST /api/v1/ordens-servico`)**:
  - Vincula `clienteId`, `aparelhoId` (validando que ambos pertencem à empresa e que o aparelho pertence ao cliente), `tecnicoId` (opcional), `relatoCliente`, `checklistEntrada` (`liga`, `telaQuebrada`, `carregadorIncluso`, `chipIncluso`, `observacoesChecklist`) e `previstaEntregaEm`.
  - Gera automaticamente **código público UUID v7**, controle de concorrência otimista (`@Version`) e registro inicial no histórico (`ABERTA`).
- **Listar OS com Filtros (`GET /api/v1/ordens-servico`)**:
  - Consulta paginada otimizada (sem N+1) com filtros por `status`, `clienteId`, `tecnicoId` e período.
- **Detalhe da OS (`GET /api/v1/ordens-servico/{id}`)**:
  - Retorna todos os dados da OS, checklist de entrada e linha do tempo completa do histórico.

---

## 5. Mapa Rápido de Endpoints (v1)

| Recurso | Endpoints Principais |
| :--- | :--- |
| **Autenticação** | `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET /api/v1/usuarios/me` |
| **Empresas (SaaS)** | `GET /api/v1/empresas`, `POST /api/v1/empresas`, `PUT /api/v1/empresas/{id}` |
| **Usuários** | `GET /api/v1/usuarios`, `POST /api/v1/usuarios`, `PUT /api/v1/usuarios/{id}`, `PUT /api/v1/usuarios/{id}/senha` |
| **Clientes** | `GET /api/v1/clientes?termo=...`, `POST /api/v1/clientes`, `PUT /api/v1/clientes/{id}` |
| **Aparelhos** | `GET /api/v1/aparelhos?clienteId=...`, `POST /api/v1/aparelhos`, `PUT /api/v1/aparelhos/{id}` |
| **Catálogo Celulares** | `GET /api/v1/celulares?fabricante=...`, `GET /api/v1/celulares/fabricante-paginado` |
| **Ordens de Serviço** | `GET /api/v1/ordens-servico`, `GET /api/v1/ordens-servico/{id}`, `POST /api/v1/ordens-servico` |

> Todos os erros da API seguem o padrão **RFC 9457 (`ProblemDetail`)**, retornando `type`, `title`, `status`, `detail` e `fields` (quando há erro de validação de formulário).

---

## 6. Comandos de Validação (Testes e Build)

```bash
# Backend (testes unitários + integração)
cd atlas-os-backend && ./mvnw test

# Frontend (testes Vitest + build de produção)
cd atlas-os-frontend && npm run test:ci && npm run build
```
