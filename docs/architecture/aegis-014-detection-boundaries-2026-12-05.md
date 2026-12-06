# AEGIS-014 — Revisão complementar de Detection Boundaries

Data: 2026-12-05.

Issue: https://github.com/kayquemigueldev/aegis/issues/14

Branch: `feature/aegis-014-detection-boundaries`.

HEAD validado: `be3d8f4`.

Base local e main remota consultada: `00d1320`.

Estado: **PARCIAL — aguardando PR, CI e aceite formal**.

## 1. Objetivo

Complementar as revisões anteriores da AEGIS-014,
isolando a camada de aplicação de detecção dos
detalhes de HTTP, Spring Data e Spring Security.

Este documento preserva o histórico das revisões
anteriores e registra apenas evidências adicionais.

## 2. Implementações

- Exceções de autorização independentes de HTTP.
- Mapeamento de erros na fronteira da API.
- Modelos próprios de paginação na aplicação.
- Conversão entre paginação de aplicação e Spring Data
  concentrada no adaptador de persistência.
- `SensorAccessPolicy` independente de exceções HTTP.
- `DetectionAlertAccessContext` independente de
  tipos do Spring Security.
- `DetectionAlertAccessContextMapper` na API.
- `DetectionAlertQueryService` sem dependências de
  `Authentication` ou `SensorAccessPolicy`.
- Nova regra ArchUnit de isolamento da aplicação.
- Testes de autorização e regressão preservados.

## 3. Commits exclusivos

1. `da506cd` — Decouple detection alert errors from HTTP.
2. `e3d333a` — Isolate detection pagination from Spring Data.
3. `459eddd` — Decouple sensor access policy from HTTP.
4. `8b5fec7` — Isolate detection application from Spring Security.
5. `be3d8f4` — Document feature module boundaries.

Total: 5 commits exclusivos e 23 arquivos alterados
em relação à base `00d1320`.

## 4. Evidências locais

Comando de validação anterior:
`./mvnw -q clean verify`.

Ambiente verificado:
- Java 21.
- Spring Boot 4.1.2.
- PostgreSQL 17 isolado em `127.0.0.1:55436`.
- Flyway V1–V10.

Resultados:
- 370 testes aprovados.
- 57 suítes.
- 17 testes ArchUnit.
- Zero falhas, erros ou testes ignorados.

Auditoria:
`python3 scripts/audit-architecture.py --check`.

Resultados:
- 73 arquivos Java de produção.
- Zero violações das regras configuradas.
- Três observações arquiteturais.
- Zero declarações de pacote ausentes.
- Baseline atualizado.

A validação completa foi executada antes do
commit exclusivamente documental da ADR 0004.
Não houve alteração de código após essa validação.

## 5. Decisão arquitetural proposta

Documento:
`docs/architecture/adr/0004-feature-module-boundaries.md`.

Manter a organização por módulos funcionais,
com separação interna por responsabilidades.

As três observações do auditor permanecem:
- Interfaces REST dentro de `detection/api`.
- Adaptadores dentro de `detection/persistence`.
- Camadas de segurança sob a árvore `security`.

As observações são estruturais e não representam,
isoladamente, violações das regras existentes.

A ADR permanece PROPOSTA, sujeita à revisão do PR.

## 6. Limitações

- O auditor estático não comprova todos os fluxos.
- As regras ArchUnit cobrem fronteiras selecionadas,
  não o isolamento absoluto do sistema.
- A configuração local de testes não comprova
  reprodução em ambiente totalmente limpo.
- CI e análise de dependências no PR pendentes.
- A aceitação arquitetural formal ainda não ocorreu.
- Os requisitos RNF-009 e RNF-011 continuam
  vinculados à AEGIS-014, sem aceite automático.

## 7. Próximos critérios de verificação

1. Revisar as alterações contra a main do GitHub.
2. Publicar a branch validada.
3. Abrir PR para `main`, vinculando a issue #14.
4. Confirmar Backend CI e OSV-Scanner PR Scan.
5. Revisar a ADR 0004 e os contratos afetados.
6. Registrar a decisão formal de aceite.

Não encerrar automaticamente a AEGIS-014.

## 8. Referências

- `docs/architecture/audit-baseline.md`
- `docs/architecture/module-contracts.md`
- `docs/architecture/adr/0004-feature-module-boundaries.md`
- `docs/architecture/sprint-059-aegis-014-review.md`
- `docs/architecture/aegis-014-security-boundaries-2026-12-01.md`
