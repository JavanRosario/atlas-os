# Atlas OS

Sistema SaaS multi-tenant para gestão de assistências técnicas de celulares e eletrônicos — cadastro de empresas, usuários, clientes, aparelhos (integrados a catálogo global de celulares) e ordens de serviço.

## Stack Tecnológica

| Camada | Tecnologias |
| :--- | :--- |
| **Backend** | Java 25 LTS, Spring Boot 4.x, Spring Security (JWT / RBAC), Spring Data JPA, Flyway, PostgreSQL 17, MapStruct, SpringDoc OpenAPI 3, RFC 9457 (`ProblemDetail`) |
| **Frontend** | React 19, Vite, Material UI (MUI v6), React Router, Axios, React Hook Form, Vitest |
| **Qualidade & CI/CD** | GitHub Actions (`ci-pr.yml` e `pos-merge.yml`), JUnit 5, Testcontainers (PG 17), Vitest, Trivy |

## Estrutura do Repositório

```text
atlas-os/
├── atlas-os-backend/    # API REST Java 25 + Spring Boot 4 (Maven)
├── atlas-os-frontend/   # Aplicação Web React + Vite + MUI
├── docs/                # Especificações, Guia de Uso (MD e PDF) e backlog
└── .github/workflows/   # Esteiras CI/CD (PR e Pós-Merge)
```

> **Dica para IDE**: abra `atlas-os-backend` no IntelliJ IDEA (pelo `pom.xml`) e `atlas-os-frontend` em uma janela separada (VS Code ou IDE web) para manter os contextos Java e Node completamente isolados.

## Execução Rápida

### 1. Backend (porta `8081`)
```bash
cd atlas-os-backend
./mvnw spring-boot:run
```
- Swagger UI: `http://localhost:8081/swagger-ui.html`

### 2. Frontend (porta `5173`)
```bash
cd atlas-os-frontend
npm ci
npm run dev
```
- Interface Web: `http://localhost:5173`

## Documentação e Guia de Uso

- **Guia de Uso (Markdown)**: `docs/GUIA-DE-USO.md`
- **Guia de Uso (PDF)**: `docs/Guia-de-Uso-Atlas-OS.pdf`
- **Especificação de Requisitos**: `docs/requisitos-atlas-os.md`
