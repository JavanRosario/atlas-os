# Especificação de Requisitos & Mapa do Produto — Atlas OS

> **Produto**: Atlas OS — Plataforma SaaS multi-tenant para gestão de Assistências Técnicas de Celulares (Web React + API Java/Spring Boot).  
> **Stack Frontend**: Vite + React (JavaScript) + Material UI (MUI) + React Router + Axios + Context API + React Hook Form (tema claro corporativo minimalista com foco em produtividade de balcão/desktop).  
> **Stack Backend**: Java 25 LTS + Spring Boot 4.x + Spring Security (`SecurityChecks` + `SecurityAnnotations`) + `ProblemDetail` nativo (RFC 9457) + DDD/CQRS leve (`*QueryService`) + JPA Auditing & `@Version` + UUID v7 + PostgreSQL 17 + Flyway + Testcontainers (`@ServiceConnection`) + Docker Hardened + CI/CD DevSecOps (Trivy/JaCoCo/Sonar) + Kubernetes/Helm.  
> **Metodologia**: Karl Wiegers (*Software Requirements*), Mike Cohn (*User Stories Applied — INVEST/Gherkin*), Jeff Patton (*User Story Mapping*) e Ian Sommerville (*Engenharia de Software*).  
> **Versão**: 2.0 • **Data**: 2026-12-03

---

## 1. Visão do Produto & Objetivos de Negócio (OBJ)

O **Atlas OS** é um sistema web SaaS multi-tenant voltado para assistências técnicas de celulares e dispositivos móveis, permitindo controlar ponta a ponta a operação da loja — da recepção do aparelho e diagnóstico técnico até estoque de peças, aprovação do orçamento pelo cliente, garantia e controle financeiro.

| ID | Objetivo de Negócio | Indicador de Sucesso (KPI) |
| :--- | :--- | :--- |
| **OBJ-01** | Eliminar controles em papel/planilha na abertura e acompanhamento de Ordens de Serviço (OS). | 100% das OS registradas digitalmente com checklist e recibo/PDF. |
| **OBJ-02** | Reduzir retrabalho e perguntas repetitivas de clientes sobre status do reparo. | >= 60% dos clientes consultando status pelo link público da OS. |
| **OBJ-03** | Garantir isolamento completo de dados entre assistências técnicas na mesma infraestrutura SaaS. | 0 vazamentos cross-tenant em testes de autorização e integração. |
| **OBJ-04** | Dar visibilidade real de margem por OS (peças + mão de obra - comissões) e fluxo de caixa. | Fechamento de caixa diário e relatório mensal automatizados. |

---

## 2. Personas & Matriz de Permissões (RBAC)

### 2.1 Personas
1. **`SUPER_ADMIN` (Administrador da Plataforma SaaS)**: gerencia empresas cadastradas, ativa/renova/bloqueia assinaturas, mantém o catálogo global de modelos de celulares e acompanha métricas globais da plataforma.
2. **`GERENTE` (Dono / Gerente da Assistência)**: administra sua própria empresa, cadastra usuários (`TECNICO`, `ATENDENTE`, outros `GERENTE`), controla estoque, financeiro, comissões, relatórios e todas as OS da sua loja.
3. **`TECNICO` (Técnico de Bancada)**: visualiza fila de OS atribuídas/disponíveis da sua empresa, registra diagnóstico, laudo técnico, orçamento, peças utilizadas e atualiza o andamento do reparo até `PRONTA`.
4. **`ATENDENTE` (Recepção / Balcão)**: cadastra clientes e aparelhos, abre OS com checklist de entrada, imprime comprovante, comunica orçamento ao cliente, registra aprovação/reprovação e realiza entrega/recebimento no balcão.
5. **`Cliente Final` (Público — sem login)**: consulta o andamento da sua OS via link/código UUID único e visualiza/aprova orçamento e informações de garantia.

### 2.2 Matriz RBAC (Papel × Capacidade)

| Módulo / Ação | `SUPER_ADMIN` | `GERENTE` | `TECNICO` | `ATENDENTE` | `Cliente (Público)` |
| :--- | :---: | :---: | :---: | :---: | :---: |
| Gerenciar empresas e assinaturas SaaS | Sim | Não | Não | Não | Não |
| Manter catálogo global de `Celular` (criar/editar) | Sim | Não | Não | Não | Não |
| Consultar catálogo global de `Celular` | Sim | Sim | Sim | Sim | Não |
| Gerenciar usuários da própria empresa | Sim | Sim | Não | Não | Não |
| Cadastrar/editar clientes e aparelhos da empresa | Não* | Sim | Leitura | Sim | Não |
| Abrir OS, checklist de entrada e imprimir PDF | Não* | Sim | Sim | Sim | Não |
| Registrar diagnóstico, peças na OS e reparar | Não* | Sim | Sim | Não | Não |
| Registrar aprovação/entrega da OS | Não* | Sim | Não | Sim | Aprovação online (V1) |
| Consultar status da própria OS por código UUID | — | — | — | — | Sim |
| Gerenciar estoque de peças (entrada/ajuste) | Não* | Sim | Leitura/Uso OS | Leitura | Não |
| Financeiro, caixa, comissões e relatórios | Não* | Sim | Ver própria comissão | Receber OS no balcão | Não |

*\*`SUPER_ADMIN` opera no nível da plataforma; suporte a dados de uma loja só ocorre mediante perfil/impersonação auditada (V2).*

---

## 3. Regras de Negócio (RN)

| ID | Regra de Negócio |
| :--- | :--- |
| **RN-01** | **Isolamento Multi-Tenant Obrigatório**: toda entidade operacional (`Cliente`, `Aparelho`, `OrdemServico`, `Peca`, `MovimentacaoEstoque`, `LancamentoFinanceiro`) pertence a exatamente uma `Empresa` (`empresa_id`). O `empresa_id` é sempre extraído do token JWT do usuário autenticado — jamais aceito diretamente do corpo/query da requisição para perfis de loja. |
| **RN-02** | **Validade da Assinatura**: se `empresa.statusAssinatura == false` ou `empresa.validade < agora (UTC)`, operações de escrita daquela empresa são bloqueadas com resposta padronizada RFC 9457 (`403 Forbidden`), permitindo apenas leitura/exportação ou regularização pelo `SUPER_ADMIN`. |
| **RN-03** | **Identidade e Credenciais**: o e-mail do usuário é único no sistema (normalizado com `trim` e minúsculas) e usado como `username` na autenticação. Senhas são armazenadas exclusivamente com hash `BCrypt` (nunca em texto plano nem expostas em logs/`toString()`). |
| **RN-04** | **Máquina de Estados da Ordem de Serviço** *(Enum rico `StatusOrdemServico`)*: transições válidas são controladas dentro do próprio enum (com `setStatus` privado na entidade):<br>• `ABERTA` → `EM_ANALISE`, `CANCELADA`<br>• `EM_ANALISE` → `AGUARDANDO_APROVACAO`, `SEM_REPARO`, `CANCELADA`<br>• `AGUARDANDO_APROVACAO` → `APROVADA`, `REPROVADA`, `CANCELADA`<br>• `APROVADA` → `EM_REPARO`, `AGUARDANDO_PECA`, `CANCELADA`<br>• `AGUARDANDO_PECA` → `EM_REPARO`, `CANCELADA`<br>• `EM_REPARO` → `PRONTA`, `AGUARDANDO_PECA`, `SEM_REPARO`<br>• `PRONTA` / `REPROVADA` / `SEM_REPARO` → `ENTREGUE`<br>• `ENTREGUE` e `CANCELADA` são estados terminais. |
| **RN-05** | **Código Público UUID v7 na OS**: toda `OrdemServico` possui `Long id` interno (PK) e `UUID codigo` público gerado com **UUID v7 (ordenado por tempo via `IdGenerator`)** no `@PrePersist` (evitando fragmentação de índice B-Tree no PostgreSQL), além de número sequencial por empresa (ex.: `OS-2026-0001`). Rotas públicas usam apenas `codigo`. |
| **RN-06** | **Precisão Monetária**: todos os valores monetários (mão de obra, peças, descontos, total da OS, lançamentos financeiros e comissões) utilizam `BigDecimal` (`NUMERIC(12,2)`) com `RoundingMode.HALF_UP`. Valor total da OS = `soma(itens/peças) + valorMaoDeObra - desconto` (nunca negativo). |
| **RN-07** | **Garantia Automática**: ao transicionar a OS para `ENTREGUE` com reparo concluído (`PRONTA -> ENTREGUE`), o sistema registra `dataEntrega` (UTC) e calcula `dataFimGarantia = dataEntrega + diasGarantia` (padrão 90 dias, editável por OS/empresa). OS `REPROVADA` ou `SEM_REPARO` entregue não gera garantia de reparo. |
| **RN-08** | **Consistência Atômica de Estoque**: ao vincular uma peça à OS, o sistema valida saldo disponível (`quantidadeAtual >= quantidadeSolicitada`) e baixa o estoque na mesma transação. Se a peça for removida da OS ou a OS for cancelada antes da entrega, o saldo é estornado automaticamente com registro em `MovimentacaoEstoque`. |
| **RN-09** | **Integração OS → Financeiro & Comissões**: ao concluir o pagamento/entrega de uma OS aprovada, o sistema gera lançamento de receita (`LancamentoFinanceiro`) vinculado à OS e à forma de pagamento, e calcula a comissão do técnico responsável (percentual sobre mão de obra ou valor líquido, conforme regra da empresa). |
| **RN-10** | **Checklist de Entrada & Trilha de Auditoria**: toda abertura de OS registra checklist do aparelho (liga/desliga, tela trincada, botões, câmera, chip/SD, acessórios, observações) e toda mudança de status grava registro imutável em `HistoricoOrdemServico` (status anterior, novo status, usuário, data UTC e motivo/observação). |
| **RN-11** | **Padronização de Data/Hora em UTC**: JVM e banco operam em UTC (`TimeZone.setDefault(UTC)`), timestamps persistidos e retornados em ISO-8601 UTC (`Instant`/`OffsetDateTime`), com conversão para fuso do usuário no frontend React. |
| **RN-12** | **Catálogo Global de `Celular`**: modelos de celulares (`tb_dados_celular`) são compartilhados entre todas as empresas como base de conhecimento técnico; o `Aparelho` do cliente pode referenciar um `Celular` do catálogo ou informar modelo customizado. |
| **RN-13** | **Privacidade / LGPD no Portal Público**: a consulta pública da OS via UUID exibe apenas número da OS, modelo do aparelho, status atual, linha do tempo resumida, valor do orçamento, previsão de entrega e validade da garantia — jamais expõe CPF, telefone completo, endereço ou senha de desbloqueio. |
| **RN-14** | **Integridade na Exclusão**: registros referenciados em outras tabelas (ex.: `Cliente` com OS, `Peca` com movimentações, `Empresa` com usuários) não podem ser excluídos fisicamente, retornando `409 Conflict` (`EntidadeEmUsoException`) e oferecendo desativação lógica (`ativo = false`). |

---

## 4. Requisitos Funcionais (RF) — Priorizados com MoSCoW

### Épico 1 — Base Técnica, Padronização Arquitetural e Infraestrutura (`BASE`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-01** | Alinhar `Estado`/`Cidade` à `V002`, ampliar `nm_telefone` (`V006`), isolar `afterMigrate.sql` em `db/testdata/`, configurar `spring.profiles.group` em YAML (`base`, `development-env`, `docker-env`, `production-env`), UTC, `open-in-view=false` e `SpringDataAuditingConfig` (`@EnableJpaAuditing`). | Must | RN-11 |
| **RF-02** | Centralizar tratamento de erros REST via `ApiExceptionHandler` usando **`ProblemDetail` nativo do Spring** (RFC 9457) mapeando `400` (`fields` via `MessageSource`), `403`, `404`, `409` (unicidade/em uso/lock otimista), `422` (`NegocioException`) e `500`. | Must | RN-14 |
| **RF-03** | Refatorar `Celular` para **CQRS leve** (`CelularQueryService` separado de escrita, `domain` isolado de `api`, sem `Specification.where()`), configurar `SpringDocConfig` com Bearer JWT e criar infraestrutura de testes **Testcontainers PostgreSQL 17 (`@ServiceConnection`) + classes base `*IT`**. | Should | RN-12 |

### Épico 2 — Autenticação, Multi-Tenant e Gestão de Usuários (`AUTH`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-04** | Autenticar usuários por e-mail e senha via Spring Security 6 + JWT (access token + refresh token), embutindo claims `usuario_id`, `empresa_id` e `authorities` (`ROLE_*`). | Must | RN-01, RN-03 |
| **RF-05** | Implementar autorização por método com meta-anotações `@CheckSecurity` e componente `SecurityChecks` (`OAuth2SecurityChecksImpl`), validando papel, tenant e validade da assinatura. | Must | RN-01, RN-02 |
| **RF-06** | Permitir que `GERENTE` cadastre, edite, liste, ative/inative usuários da própria empresa (`GERENTE`, `TECNICO`, `ATENDENTE`) e que cada usuário altere a própria senha. | Must | RN-01, RN-03 |
| **RF-07** | Construir base do frontend React (Vite + JS + Material UI tema claro corporativo), tela de Login, `AuthContext`, interceptor Axios JWT, rotas protegidas por papel e layout shell com menu lateral e cabeçalho da empresa ativa. | Must | RN-01, RN-02 |

### Épico 3 — Clientes, Aparelhos e Catálogo de Celulares (`CLI`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-08** | Permitir CRUD e busca paginada de `Cliente` por nome, telefone ou CPF/CNPJ dentro da empresa autenticada, com endereço completo e inativação lógica. | Must | RN-01, RN-14 |
| **RF-09** | Permitir cadastrar e listar `Aparelho` vinculados a um `Cliente` (IMEI/nº série, cor, modelo vinculado ao catálogo `Celular` ou livre, observações) com histórico de OS daquele aparelho. | Must | RN-01, RN-12 |
| **RF-10** | Disponibilizar consulta filtrada ao catálogo de `Celular` (já existente no backend) integrada ao formulário de cadastro de aparelho no frontend, e CRUD do catálogo restrito ao `SUPER_ADMIN`. | Should | RN-12 |

### Épico 4 — Ordens de Serviço (Core do Negócio) (`OS`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-11** | Permitir abertura de `OrdemServico` vinculando `Cliente`, `Aparelho`, defeito relatado, prioridade, previsão de entrega e checklist de entrada, gerando número sequencial da loja + `codigo` UUID. | Must | RN-01, RN-05, RN-10 |
| **RF-12** | Permitir consulta paginada e filtros avançados de OS (por status, cliente, técnico, período, nº da OS ou IMEI) e visualização em quadro de status (bancada) no frontend. | Must | RN-01 |
| **RF-13** | Permitir ao `TECNICO`/`GERENTE` registrar laudo técnico, diagnóstico, itens de serviço/mão de obra, desconto e gerar orçamento da OS em `BigDecimal`. | Must | RN-04, RN-06 |
| **RF-14** | Expor sub-recursos idempotentes de transição de status (`PUT /v1/ordens-servico/{codigo}/analise`, `/orcamento`, `/aprovacao`, `/reparo`, `/aguardando-peca`, `/pronta`, `/entrega`, `/cancelamento`) validando a máquina de estados e gravando `HistoricoOrdemServico`. | Must | RN-04, RN-07, RN-10 |
| **RF-15** | Gerar comprovante de entrada e recibo/termo de garantia da OS em PDF (com QR Code apontando para o link público de acompanhamento). | Must | RN-05, RN-07, RN-13 |
| **RF-16** | Permitir anexar fotos do aparelho na entrada/reparo (porta `FotoStorageService` com adapter `Local` em dev e `S3`/R2 em prod). | Could | RN-01, RN-10 |

### Épico 5 — Portal Público do Cliente & Notificações (`PORTAL`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-17** | Expor endpoint público (`GET /v1/public/ordens-servico/{codigo}`) e tela pública em React + MUI para o cliente acompanhar status, linha do tempo, orçamento e garantia sem login. | Should | RN-05, RN-13 |
| **RF-18** | Permitir que o cliente aprove ou reprove o orçamento diretamente pelo link público (com registro de IP/timestamp no histórico), disparando evento de domínio. | Should | RN-04, RN-10, RN-13 |
| **RF-19** | Enviar notificações automáticas (e-mail via Domain Events + `@TransactionalEventListener`, e link rápido pré-formatado para WhatsApp Web/API) quando a OS entrar em `AGUARDANDO_APROVACAO` ou `PRONTA`. | Should | RN-10, RN-13 |

### Épico 6 — Estoque de Peças & Insumos (`EST`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-20** | Permitir CRUD de `Peca` por empresa (SKU/código, nome, modelo compatível, fornecedor, preço de custo, preço de venda, estoque atual e estoque mínimo) com alerta de estoque baixo. | Should | RN-01, RN-06, RN-14 |
| **RF-21** | Registrar entradas, saídas manuais e ajustes de inventário em `MovimentacaoEstoque` (auditável por usuário e data UTC). | Should | RN-01, RN-08, RN-11 |
| **RF-22** | Vincular peças do estoque diretamente nos itens da `OrdemServico` com baixa automática ao adicionar e estorno automático ao remover/cancelar OS. | Should | RN-06, RN-08 |

### Épico 7 — Financeiro, Caixa, Comissões & Relatórios (`FIN`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-23** | Permitir configurar `FormaPagamento` por empresa (Dinheiro, Pix, Débito, Crédito, taxa percentual opcional) e registrar recebimento na entrega da OS. | Should | RN-01, RN-06, RN-09 |
| **RF-24** | Gerenciar `LancamentoFinanceiro` (Contas a Receber / Contas a Pagar, categorias, status `PENDENTE`/`PAGO`/`CANCELADO`, vencimento) e fluxo de caixa diário/mensal. | Should | RN-01, RN-06, RN-09 |
| **RF-25** | Calcular e listar comissões dos técnicos com base nas OS entregues por período, permitindo marcar repasses como pagos. | Could | RN-06, RN-09 |
| **RF-26** | Exibir Dashboard gerencial com KPIs (OS abertas/em reparo/prontas/atrasadas, faturamento no período, ticket médio, peças em estoque crítico, ranking de defeitos/modelos) via queries Criteria/projeções dedicadas. | Should | RN-01, RN-06 |

### Épico 8 — Administração SaaS & Gestão de Empresas (`SAAS`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-27** | Permitir ao `SUPER_ADMIN` cadastrar, editar e listar `Empresa` (nome fantasia, CNPJ, telefone, logo/dados para recibo, status e validade da assinatura) + onboarding do primeiro `GERENTE`. | Must | RN-02, RN-14 |
| **RF-28** | Permitir ao `SUPER_ADMIN` ativar, suspender e renovar validade da assinatura das empresas com histórico de renovações. | Should | RN-02 |
| **RF-29** | Criar fluxo de auto-cadastro (trial de 14 dias) para novas assistências técnicas + painel de métricas globais SaaS (empresas ativas, vencendo em 7 dias, inadimplentes). | Could | RN-02, RN-03 |

### Épico 9 — Infraestrutura, Docker, CI/CD DevSecOps & Deploy Cloud (`INFRA`)
| ID | Requisito Funcional | Prioridade | RNs |
| :--- | :--- | :---: | :--- |
| **RF-30** | Disponibilizar `Dockerfile` endurecido (Alpine non-root `USER spring`, `HEALTHCHECK`, `-XX:MaxRAMPercentage=75.0`), `docker-compose.yml` modular (`tools` + `services` com PostgreSQL 17 `healthcheck` e LocalStack) e Actuator com probes `readiness`/`liveness`. | Must | RN-11 |
| **RF-31** | Evoluir pipeline CI/CD no GitHub Actions para padrão DevSecOps: testes `*Test`/`*IT` (Testcontainers), cobertura **JaCoCo**, Quality Gate (**SonarCloud**), varredura de vulnerabilidades **Trivy** (`CRITICAL,HIGH`) e **Semantic Release**. | Should | — |
| **RF-32** | Preparar empacotamento de deploy em produção (Kubernetes/Helm Chart com `startupProbe`/`livenessProbe`/`readinessProbe`, `checksum/config` e `checksum/secret`, `requests.memory == limits.memory`, HPA, Ingress HTTPS e `logback-spring.xml` estruturado). | Could | RN-11 |

---

## 5. Requisitos Não-Funcionais (RNF)

| ID | Categoria | Critério Mensurável |
| :--- | :--- | :--- |
| **RNF-01** | **Segurança / Auth** | Autenticação stateless via JWT assinado (RSA/HMAC com segredo externalizado via variável de ambiente), senhas com `BCrypt`, autorização por `@CheckSecurity` e CORS restrito às origens configuradas. |
| **RNF-02** | **Isolamento Multi-Tenant** | 100% das queries de entidades de negócio filtram por `empresa_id` autenticado; testes de integração obrigatórios provando que um usuário da Empresa A recebe `404`/`403` ao tentar acessar recursos da Empresa B. |
| **RNF-03** | **Padronização de Erros** | Toda resposta `4xx`/`5xx` segue RFC 9457 (`type`, `title`, `status`, `detail`, `instance`, `timestamp`, `fields`) em `application/problem+json` sem jamais vazar stack trace ou SQL ao cliente. |
| **RNF-04** | **Performance & JPA** | Endpoints paginados (`@PageableDefault`) com tradução segura de sort; consultas com associações protegidas contra N+1 (`fetch` condicional em Specifications); respostas de listagem p95 < 300 ms em carga normal. |
| **RNF-05** | **Evolução de Banco** | Schema gerenciado 100% por Flyway (`V00X__descricao-em-portugues.sql`), migrações imutáveis após merge, índices explícitos em todas as FKs (`empresa_id`, `cliente_id`, `ordem_servico_id`), `ddl-auto=validate` no CI/produção. |
| **RNF-06** | **Qualidade & Testes** | Separação Maven Surefire (`*Test` unitários) e Failsafe (`*IT` integração); cobertura mínima de regras críticas (máquina de estados da OS, isolamento multi-tenant, estoque, autenticação) executada em todo PR no GitHub Actions. |
| **RNF-07** | **Documentação API** | Contratos OpenAPI 3 via SpringDoc com esquemas de erro globais e botão Authorize (JWT) funcionando em `dev`, mantendo anotações Swagger isoladas em interfaces `*ControllerOpenApi` quando crescerem. |
| **RNF-08** | **Usabilidade / Tema Corporativo** | Interface React + Material UI (tema claro corporativo minimalista, alta densidade informacional para balcão/desktop e responsiva para técnico na bancada e cliente no portal público mobile). |
| **RNF-09** | **Observabilidade** | Logs estruturados via SLF4J/Logback (`application-dev.properties` vs `application-prod.properties`), zero `System.out.println` ou `printStackTrace()`, correlação por `usuario_id`/`empresa_id` em operações críticas. |
| **RNF-10** | **Idioma & Padrão de Código** | 100% dos identificadores de domínio, endpoints, migrations e testes do `atlas-os` em PT-BR seguindo a arquitetura modular e boas práticas de Java 21 e Spring REST. |

---

## 6. User Story Mapping — Fatiamento em Releases (Jeff Patton)

```
Espinha Dorsal (Jornada):
[Base/Infra] -> [Login & Tenant] -> [Clientes & Aparelhos] -> [Ordem de Serviço] -> [Portal Cliente] -> [Estoque] -> [Financeiro & BI] -> [Gestão SaaS]

Release 1 — MVP (Operação real de 1+ lojas ponta a ponta):
  • BASE-01, BASE-02, BASE-03
  • AUTH-01 (Concluído*), AUTH-02, AUTH-03, AUTH-04, AUTH-05
  • SAAS-01 (Cadastro de Empresa + primeiro Gerente)
  • CLI-01, CLI-02, CLI-03
  • OS-01, OS-02, OS-03, OS-04, OS-05

Release 2 — V1 (Transparência ao cliente, Estoque e Financeiro):
  • PORTAL-01, PORTAL-02, PORTAL-03
  • EST-01, EST-02, EST-03
  • FIN-01, FIN-02, FIN-03
  • SAAS-02 (Gestão de assinatura e bloqueio automático)

Release 3 — V2 (Escala SaaS, Comissões, Fotos e Auto-cadastro):
  • OS-06 (Upload de fotos Local/S3)
  • FIN-04 (Comissões de técnicos)
  • SAAS-03 (Trial / Onboarding self-service + Dashboard SaaS)
```

---

## 7. Quadro Kanban — Colunas, DoR e DoD

### Colunas do GitHub Projects
1. **`Backlog`** — Histórias mapeadas aguardando priorização/refinamento.
2. **`Pronto (Ready)`** — Atende ao DoR e pronta para puxar.
3. **`Em Andamento (In Progress)`** — Em desenvolvimento ativo *(limite WIP recomendado: 2 cards)*.
4. **`Em Revisão (In Review)`** — PR aberto, CI verde e revisão de código contra o checklist arquitetural do projeto.
5. **`Concluído (Done)`** — Mergeado na `main` atendendo ao DoD.

### Definition of Ready (DoR)
- User Story no padrão INVEST + critérios de aceitação em Gherkin definidos.
- Regras de negócio (RN) e impacto de banco/Flyway identificados.
- Dependências bloqueantes já concluídas.

### Definition of Done (DoD)
- Código 100% em PT-BR seguindo a padronização arquitetural do projeto (`@Getter`/`@Setter`/`@EqualsAndHashCode` no `@Id`, DTOs separados de `@Entity`, domínio isolado da camada web).
- Migração Flyway forward em português (`V00X__...sql`) com índices nas FKs (quando houver mudança de schema).
- Testes unitários (`*Test`) e de integração/repositório passando (`mvn verify`) + build Vite/React verde (`npm run build`, quando envolver frontend).
- Revisão de código sem bloqueadores e documentação técnica atualizada.

---

## 8. Backlog Completo (47 Cards INVEST + Gherkin — Backend Java/Spring + Infra + Frontend React/MUI)

> Todos os **47 cards** (30 de domínio/API + **3 cards do épico `INFRA`** + **14 cards granulares do épico `FRONT`**) estão em `kanban-atlas-os.json` para sincronização automática no GitHub Projects via `importar-github-projects.ps1`.

### 8.1 Cards de Domínio, Backend e Integração Fullstack (30 cards)
| Código | Release | Épico | Camada | Prioridade | Status Inicial | Título Resumido | RFs |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- | :--- |
| **BASE-01** | MVP | Base | backend | Alta | Ready | Alinhar `Estado`/`Cidade`, ampliar telefone, `spring.profiles.group` YAML, `afterMigrate` em `dev`, UTC e `SpringDataAuditingConfig` | RF-01 |
| **BASE-02** | MVP | Base | backend | Alta | Ready | Implementar exceções de domínio e `ApiExceptionHandler` com `ProblemDetail` nativo (400/403/404/409/422/500) | RF-02 |
| **BASE-03** | MVP | Base | backend | Média | Backlog | Desacoplar `Celular` (CQRS `QueryService`), `SpringDocConfig` JWT e base Testcontainers Postgres 17 (`@ServiceConnection`) | RF-03 |
| **AUTH-01** | MVP | Auth | backend | Alta | In Review | Modelar `Empresa`, `Usuario` (`UserDetails`), `PerfilUsuario` (4 papéis), repositórios e migração `V005` | RF-04 |
| **AUTH-02** | MVP | Auth | backend | Alta | Ready | Autenticação JWT (login, refresh, `BCrypt`, `AuthUserDetailService`, `/usuarios/me` e reset senha com `VerificationTokenHasher`) | RF-04 |
| **AUTH-03** | MVP | Auth | backend | Alta | Backlog | `ResourceServerConfig`, interface `SecurityChecks`, `OAuth2SecurityChecksImpl`, `SecurityAnnotations`, multi-tenant e assinatura | RF-05 |
| **AUTH-04** | MVP | Auth | backend | Alta | Backlog | CRUD de usuários da empresa (CQRS `QueryService` + `CadastroUsuarioService`) e alteração da própria senha | RF-06 |
| **AUTH-05** | MVP | Auth | frontend | Alta | Backlog | Criar tela de Login (React + MUI + React Hook Form) integrada ao `AuthContext` | RF-07 |
| **SAAS-01** | MVP | SaaS | backend | Alta | Backlog | Implementar API de cadastro/listagem de `Empresa` (tenant) com criação do `GERENTE` inicial pelo `SUPER_ADMIN` | RF-27 |
| **CLI-01** | MVP | Clientes | backend | Alta | Backlog | Implementar CRUD paginado e `ClienteQueryService` isolado por empresa (com endereço, índices FK e inativação) | RF-08 |
| **CLI-02** | MVP | Clientes | backend | Alta | Backlog | Implementar CRUD de `Aparelho` vinculado ao `Cliente` e integrado ao catálogo global de `Celular` | RF-09, RF-10 |
| **CLI-03** | MVP | Clientes | frontend | Alta | Backlog | Criar telas React + MUI de Clientes, Aparelhos e autocomplete do catálogo de Celulares | RF-08, RF-09, RF-10 |
| **OS-01** | MVP | OS | backend | Alta | Backlog | Modelar `OrdemServico` (UUID v7, `@Version`, Auditoria JPA, `StatusOrdemServico`, `ChecklistEntrada`, `Historico`) + Flyway + `*TestDataBuilder` | RF-11, RF-13 |
| **OS-02** | MVP | OS | backend | Alta | Backlog | Abertura de OS (`EmissaoOrdemServicoService`) + `OrdemServicoQueryService` (CQRS sem N+1 / `@EntityGraph`) | RF-11, RF-12 |
| **OS-03** | MVP | OS | backend | Alta | Backlog | Orçamento em `BigDecimal`, laudo técnico, endpoints de transição idempotentes (204), `@Version` e cálculo de garantia | RF-13, RF-14 |
| **OS-04** | MVP | OS | backend | Alta | Backlog | Gerar PDF da OS (`OrdemServicoReportService` — comprovante + garantia + QR Code) via `application/pdf` | RF-15 |
| **OS-05** | MVP | OS | frontend | Alta | Backlog | Integrar camada de serviços Axios de OS e download de PDF no React | RF-11..RF-15 |
| **PORTAL-01** | V1 | Portal | backend | Média | Backlog | Expor consulta pública da OS por `codigo` UUID v7 (DTO LGPD + Rate Limit) | RF-17 |
| **PORTAL-02** | V1 | Portal | backend | Média | Backlog | Expor endpoints públicos de aprovação/reprovação online do orçamento da OS com registro de IP e histórico | RF-17, RF-18 |
| **PORTAL-03** | V1 | Portal | backend | Média | Backlog | Notificações por e-mail assíncronas via Domain Events (`@TransactionalEventListener` + `@Async` + `EnvioEmailService` / Outbox) | RF-19 |
| **EST-01** | V1 | Estoque | backend | Média | Backlog | CRUD de `Peca` (`@Version`, auditoria), alerta de estoque mínimo e `MovimentacaoEstoque` | RF-20, RF-21 |
| **EST-02** | V1 | Estoque | backend | Média | Backlog | Integrar peças do estoque na `OrdemServico` com baixa/estorno atômicos e proteção de concorrência (`@Version` / lock pessimista) | RF-22 |
| **EST-03** | V1 | Estoque | frontend | Média | Backlog | Integrar seletor de peças do estoque e saldo disponível no orçamento da OS (React + MUI) | RF-20..RF-22 |
| **FIN-01** | V1 | Financeiro | backend | Média | Backlog | Implementar `FormaPagamento`, `LancamentoFinanceiro` (`BigDecimal` + auditoria) e receita automática na entrega da OS | RF-23, RF-24 |
| **FIN-02** | V1 | Financeiro | backend | Média | Backlog | Implementar `DashboardQueryService` (Criteria `builder.construct` / Native / Views com `timeOffset`) e Fluxo de Caixa | RF-24, RF-26 |
| **FIN-03** | V1 | Financeiro | frontend | Média | Backlog | Criar serviços Axios e componentes de gráficos financeiros para o Dashboard React + MUI | RF-23, RF-24, RF-26 |
| **SAAS-02** | V1 | SaaS | fullstack | Média | Backlog | Implementar gestão/renovação de assinatura, bloqueio automático de escrita por vencimento e banner de alerta no React | RF-28 |
| **OS-06** | V2 | OS | backend | Baixa | Backlog | Upload de fotos na OS com `StorageProvider` AWS S3 **Pre-Signed URLs** + LocalStack + `@FileSize`/`@FileContentType` + `HealthIndicator` | RF-16 |
| **FIN-04** | V2 | Financeiro | backend | Baixa | Backlog | Implementar API de cálculo, relatório e fechamento de comissões dos técnicos por período | RF-25 |
| **SAAS-03** | V2 | SaaS | backend | Baixa | Backlog | Implementar API de onboarding self-service (trial 14 dias com Rate Limit) e métricas globais SaaS | RF-29 |

### 8.2 Cards de Infraestrutura, Docker, CI/CD DevSecOps & Deploy (3 cards — `INFRA-01` a `INFRA-03`)
| Código | Release | Camada | Prioridade | Status Inicial | Título Resumido | RFs |
| :--- | :---: | :---: | :---: | :---: | :--- | :--- |
| **INFRA-01** | MVP | backend | Alta | Ready | Docker Hardened (Alpine non-root + Healthcheck + `MaxRAMPercentage`), `docker-compose` modular (Postgres 17 + LocalStack) e Actuator readiness | RF-30 |
| **INFRA-02** | V1 | backend | Média | Backlog | Pipeline CI/CD DevSecOps no GitHub Actions: Testcontainers, JaCoCo, Quality Gate Sonar, Trivy (`CRITICAL,HIGH`) e Semantic Release | RF-31 |
| **INFRA-03** | V2 | backend | Baixa | Backlog | Empacotamento de Deploy Produção (Kubernetes/Helm com 3 Probes, `checksum` rollout, HPA, Secrets e `logback-spring.xml`) | RF-32 |

### 8.3 Cards Granulares de Frontend React + Material UI (14 cards — `FRONT-01` a `FRONT-14`)
| Código | Release | Camada | Prioridade | Status Inicial | Título Resumido | RFs |
| :--- | :---: | :---: | :---: | :---: | :--- | :--- |
| **FRONT-01** | MVP | frontend | Alta | Ready | Setup Vite + React (JS) + Material UI (tema claro corporativo minimalista) + React Router + estrutura de pastas | RF-07 |
| **FRONT-02** | MVP | frontend | Alta | Ready | Configurar cliente Axios, interceptors JWT/refresh, `AuthContext` e Snackbar global de erros RFC 9457 | RF-07 |
| **FRONT-03** | MVP | frontend | Alta | Backlog | Criar Layout Shell corporativo MUI (Sidebar recolhível por papel, AppBar, Breadcrumbs, rotas protegidas e páginas 403/404) | RF-07 |
| **FRONT-04** | MVP | frontend | Alta | Backlog | Criar tela de Gestão de Usuários da Empresa (tabela MUI, modal criar/editar papel, ativar/inativar e alterar senha) | RF-06 |
| **FRONT-05** | MVP | frontend | Alta | Backlog | Criar tela de Gestão de Empresas SaaS para `SUPER_ADMIN` (listagem, validade assinatura e modal empresa + gerente) | RF-27 |
| **FRONT-06** | MVP | frontend | Média | Backlog | Criar tela do Catálogo Global de Celulares (filtros, especificações técnicas e CRUD para `SUPER_ADMIN`) | RF-10 |
| **FRONT-07** | MVP | frontend | Alta | Backlog | Criar tela de Abertura de OS com React Hook Form + Stepper MUI (Cliente, Aparelho, Defeito e Checklist de Entrada) | RF-11 |
| **FRONT-08** | MVP | frontend | Alta | Backlog | Criar Quadro Kanban de Bancada de OS (colunas por status, filtros por técnico/período e alternância Lista ↔ Quadro) | RF-12 |
| **FRONT-09** | MVP | frontend | Alta | Backlog | Criar tela de Detalhe da OS (timeline de histórico, laudo/orçamento, ações de status por papel e botão PDF) | RF-13, RF-14, RF-15 |
| **FRONT-10** | V1 | frontend | Média | Backlog | Criar página pública `/acompanhar/:codigo` mobile-first (status, orçamento, aprovar/reprovar) + botão WhatsApp interno | RF-17, RF-18, RF-19 |
| **FRONT-11** | V1 | frontend | Média | Backlog | Criar telas de Estoque de Peças (listagem com alerta de estoque baixo, cadastro e modal de movimentação) | RF-20, RF-21 |
| **FRONT-12** | V1 | frontend | Média | Backlog | Criar telas de Financeiro (Formas de Pagamento, Contas a Pagar/Receber, baixa de lançamentos e Fluxo de Caixa) | RF-23, RF-24 |
| **FRONT-13** | V1 | frontend | Média | Backlog | Criar Dashboard Gerencial MUI (KPIs de OS, faturamento, ticket médio, peças críticas e OS atrasadas) | RF-26 |
| **FRONT-14** | V2 | frontend | Baixa | Backlog | Criar telas V2: Galeria/Upload de fotos na OS, Extrato de Comissões, Cadastro Trial 14 dias e Painel SaaS | RF-16, RF-25, RF-29 |
