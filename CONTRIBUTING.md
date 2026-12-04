# Fluxo de Branches (GitFlow) — Atlas OS

## Branches Principais
- **`main`**: branch estável de produção. Recebe apenas merges validados vindos de `develop` (releases) ou `hotfix/*`.
- **`develop`**: branch padrão de integração contínua. Todas as features, correções e melhorias são integradas aqui antes de ir para produção.

## Branches de Trabalho (1 branch por card/issue)
Sempre crie uma branch dedicada a partir de `develop`:
- Nova funcionalidade: `feat/card-<numero>-<slug-curto>` (ex.: `feat/card-30-aparelho-inline-os`)
- Correção de bug: `fix/card-<numero>-<slug-curto>`
- Infraestrutura / manutenção: `chore/card-<numero>-<slug-curto>`

## Checklist antes de integrar em `develop`
1. Backend: `./mvnw test` 100% verde (incluindo `ArquiteturaPadraoTest`).
2. Frontend: `npm run test:ci` e `npm run build` 100% verdes.
3. Commits semânticos (`feat(...)`, `fix(...)`, `chore(...)`, `docs(...)`).
4. Merge controlado em `develop` (ou Pull Request validado pelo CI).
