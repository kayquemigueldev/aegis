# Backlog e controle do roadmap

Roadmap: AEGIS-010
Fonte de verdade: Master Roadmap v1.0 — 364 tarefas.

Estados:
- CONCLUIDO: implementação, teste e evidência confirmados.
- PARCIAL: implementação/documentação incompleta.
- PENDENTE: ausente ou não comprovado.

## Sprint 056 — Fundação documental

| ID | Entrega | Estado |
|---|---|---|
| AEGIS-004 | Escopo de funcionalidades | PARCIAL |
| AEGIS-006 | Casos de uso | PARCIAL |
| AEGIS-007 | Requisitos funcionais | PARCIAL |
| AEGIS-008 | Requisitos não funcionais | PARCIAL |
| AEGIS-009 | Versionamento | PARCIAL |
| AEGIS-010 | Backlog e milestones | CONCLUIDO |
| AEGIS-011 | Indicadores de sucesso | PARCIAL |
| AEGIS-012 | Riscos e dependências | PARCIAL |

Estados PARCIAL são intencionais: a documentação
gerada precisa ser revisada e aprovada antes do
fechamento oficial.

## Próximas dependências
1. Conferir requisitos contra todos os módulos.
2. Completar arquitetura e diagramas.
3. Organizar issues e milestones reais no GitHub.
4. Corrigir divergências de IDs sem perda histórica.
5. Auditar os critérios da release v0.1.0.

A lista integral AEGIS-001 a AEGIS-364 permanece
definida no Master Roadmap v1.0.


## Evidence register

Evidence below supports the existence of implementations.
It does not automatically establish full acceptance.

| Roadmap ID | Repository evidence | Assessment |
|---|---|---|
| AEGIS-013 | docs/architecture/adr/0001-modular-monolith.md | Architecture decision documented |
| AEGIS-025 | GitHub repository kayquemigueldev/aegis | Repository exists |
| AEGIS-026 | backend/pom.xml and Maven wrapper | Maven configured |
| AEGIS-027 | backend/src/main/java/dev/kayquemiguel/aegis/AegisApplication.java | Spring Boot application |
| AEGIS-029 | compose.yml | PostgreSQL configured |
| AEGIS-030 | backend/src/main/resources/db/migration/ | Flyway migrations V1-V10 |
| AEGIS-031 | compose.yml | Docker Compose configured |
| AEGIS-032 | .env.example | Partial environment example |
| AEGIS-034 | .github/workflows/backend-ci.yml | Automated backend build and tests |
| AEGIS-082 | backend/src/main/java/dev/kayquemiguel/aegis/detection/DetectionRule.java | Rule interface exists |
| AEGIS-083 | backend/src/main/java/dev/kayquemiguel/aegis/detection/DetectionRuleRegistry.java | Registry exists |
| AEGIS-084 | backend/src/main/java/dev/kayquemiguel/aegis/detection/DetectionEngine.java | Basic executor exists |
| AEGIS-104 | backend/src/main/java/dev/kayquemiguel/aegis/detection/PossiblePortScanDetector.java | NET-001 implemented; acceptance review pending |
| AEGIS-105 | backend/src/main/java/dev/kayquemiguel/aegis/detection/HorizontalPortScanDetector.java | NET-002 implemented; acceptance review pending |

## Traceability debt

- R-009: roadmap AEGIS-101 was used in commits for
  durable authentication recovery.
- R-009: NET-003 refers to authentication failures in
  the implementation, but unsuccessful connections
  in the original Master Roadmap.
- AEGIS-010 remains PARTIAL until GitHub issues
  and milestones are created and verified.
- Release v0.1.0 remains unverified.

## Governance gate

Before closing a roadmap task:

1. Verify the official ID and acceptance criterion.
2. Record implementation or document evidence.
3. Verify appropriate automated tests.
4. Record unresolved limitations.
5. Update the backlog and traceability matrix.
6. Confirm CI when implementation has changed.


## Sprint 056 — GitHub backlog sincronizado

- Milestone M01: https://github.com/kayquemigueldev/aegis/milestone/1
- Issues oficiais AEGIS-001 a AEGIS-038 criadas.
- Sincronizador: scripts/sync-github-roadmap.py
- Criacao confirmada em 24/11/2026.
- AEGIS-010: criterios de backlog inicial atendidos.
- As demais tarefas permanecem sujeitas a auditoria.

## Sprint 057 — Revisao de arquitetura

Revisao: `docs/architecture/sprint-057-review.md`.

| Roadmap | Estado | Evidencia |
|---|---|---|
| AEGIS-014 | PARCIAL | 5285e75 |
| AEGIS-015 | PARCIAL | 40d1caa; 2c98415 |
| AEGIS-016 | PARCIAL | fbd4731 |
| AEGIS-017 | PARCIAL | fbd4731 |
| AEGIS-018 | PARCIAL | fbd4731 |
| AEGIS-019 | PARCIAL | 533da45 |
| AEGIS-020 | PARCIAL | 533da45; 0ea36fa |
| AEGIS-021 | PARCIAL | 0ea36fa |
| AEGIS-022 | PARCIAL | 0ea36fa |
| AEGIS-023 | PARCIAL | 0ea36fa |
| AEGIS-024 | PARCIAL | 0ea36fa |

Nenhuma tarefa deste bloco foi automaticamente
encerrada. As limitacoes e proximas verificacoes
estao documentadas no relatorio da sprint.

## Sprint 058 — Infrastructure evidence review

Review: `docs/infrastructure/sprint-058-review.md`.

- AEGIS-025 to AEGIS-038 audited.
- CI success confirmed for commit `55b0f6c`.
- Isolated PostgreSQL test completed successfully.
- AEGIS-033 corrected to development/test profiles.
- Remaining acceptance limitations documented.
- No issues automatically closed.

## AEGIS-035 — Security pipeline validation

Estado: CONCLUIDO.

Evidence:
- `docs/infrastructure/dependency-security.md`
- PR #44 merged as `6dff78b`
- OSV scanner successful on PR and main
- Backend CI successful on PR and main
- First full scan: no issues found

Acceptance:
- Dependabot alerts reviewed: zero open.
- Code scanning reviewed: zero open.
- Security updates enabled (owner-confirmed).
- PR #44 and main security checks passed.
- Technical acceptance recorded on 2026-11-26.

Ongoing: monitor and triage future security findings.

## AEGIS-036 — README installation review

Estado: CONCLUIDO.

Evidence:
- README installation and execution guide
- Java 21 and PostgreSQL 17 prerequisites
- Development and test profile instructions
- Database configuration and troubleshooting
- Local Markdown link validation

Acceptance:
- Isolated clone and PostgreSQL setup validated.
- Flyway and 318 tests completed successfully.
- Backend startup and HTTP 401 verified.
- Authenticated HTTP 200 verified.
- Final README guidance reviewed.
- CI and OSV-Scanner passed on `f35d4f4`.

Technical acceptance: 2026-11-26.
GitHub issue closure remains a separate action.

## AEGIS-036/038 — Isolated smoke test evidence

Date: 2026-11-26.

AEGIS-036: CONCLUIDO — isolated installation and
authenticated API smoke tests passed.

AEGIS-038: PARCIAL — independent clone, PostgreSQL,
318 tests and HTTP startup validated. Maven cache
and second-machine limitations remain.

Evidence:
- `docs/infrastructure/reproducibility.md`
- Commit tested: `7566c76`
- HTTP 401 on protected endpoint
- Original Docker services preserved

No GitHub issues automatically closed.


## AEGIS-036 — Authentication acceptance evidence

Date: 2026-11-26.
Estado: CONCLUIDO — technical acceptance approved.

Verified:
- Isolated clone and PostgreSQL startup.
- Flyway migrations and 318 successful tests.
- Backend startup on isolated HTTP port.
- Unauthenticated request: HTTP 401.
- Authenticated request: HTTP 200.
- Original development services preserved.

Evidence:
- README.md
- docs/infrastructure/reproducibility.md
- Local logs: /tmp/aegis-auth-036.UakB1k

Acceptance:
- README installation instructions reviewed.
- Backend CI and OSV-Scanner passed on `f35d4f4`.
- Technical acceptance documented in the backlog.
- Formal GitHub issue closure to follow.

## AEGIS-037 — Release policy acceptance

Estado: CONCLUIDO — documentacao de release.

Evidence:
- `CHANGELOG.md`
- `docs/project/versioning.md`
- Release preparation and validation procedure
- Changelog maintenance rules
- Current Unreleased changes preserved
- No unverified release declared

Limitations:
- Actual release validation is a separate task.
- No version tag is created by this acceptance.

Formal GitHub issue closure pending.

## Sprint 058 — Infrastructure final acceptance register

Date: 2026-11-26.

| ID | Scope | Estado |
|---|---|---|
| AEGIS-025 | Repositório GitHub | CONCLUIDO |
| AEGIS-026 | Projeto Maven | CONCLUIDO |
| AEGIS-027 | Backend Spring Boot | CONCLUIDO |
| AEGIS-028 | Diretórios e módulos | CONCLUIDO |
| AEGIS-029 | PostgreSQL | CONCLUIDO |
| AEGIS-030 | Flyway | CONCLUIDO |
| AEGIS-031 | Docker Compose | CONCLUIDO |
| AEGIS-032 | Variáveis de exemplo | CONCLUIDO |
| AEGIS-033 | Perfis dev/test | CONCLUIDO |
| AEGIS-034 | GitHub Actions | CONCLUIDO |

Shared verification:
- Local Maven clean verify: 318 tests, zero failures.
- Isolated PostgreSQL 17 and Flyway V1-V10 validated.
- Spring Boot startup and protected HTTP API tested.
- Architecture audit: 53 Java files, zero import violations.
- Architecture review retains three observations.
- GitHub Backend CI successful on `13a2df5`.
- GitHub OSV-Scanner successful on `13a2df5`.

Scope limitations:
- AEGIS-028 accepts the existing directory structure,
  not a fully separated or final architecture.
- AEGIS-032 provides example environment settings;
  credentials must be supplied externally.
- AEGIS-033 profiles do not isolate database state.
- AEGIS-038 remains PARCIAL; clean-cache and
  cross-machine reproducibility are not yet proven.

Issue closure requires formal GitHub acceptance.

## Sprint 059 — AEGIS-014

Data: 2026-11-27.

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — aguardando CI e revisão formal | `docs/architecture/sprint-059-aegis-014-review.md` |

Evidências:
- Dez commits na branch `feature/aegis-014-architecture`.
- 324 testes aprovados no PostgreSQL isolado.
- Sete testes ArchUnit aprovados.
- Auditoria de 57 arquivos Java, sem violações
  das regras de importação configuradas.
- Três observações arquiteturais preservadas.

O histórico da Sprint 057 permanece como registro
da avaliação anterior. A nova avaliação está
documentada na revisão da Sprint 059.

A confirmação do CI e a aceitação formal
permanecem pendentes.

## Revisão complementar — 2026-12-01

| ID | Estado atual | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — nova branch validada localmente; aguardando PR, CI e aceite formal | `docs/architecture/aegis-014-security-boundaries-2026-12-01.md` |

Evidências complementares:
- PR #45 da Sprint 059 integrado à `main`.
- Branch `feature/aegis-014-security-boundaries`.
- HEAD `b87e816`, com 36 commits exclusivos.
- 26 arquivos alterados em relação à base.
- 340 testes aprovados em 51 suítes.
- 13 regras ArchUnit aprovadas.
- 67 arquivos Java auditados, zero violações
  e três observações estruturais.
- Aplicação administrativa sem dependências Spring DAO.
- Testes de regressão para administradores
  inexistentes e desativados.

A revisão da Sprint 057 e a Sprint 059
permanecem preservadas como histórico.

Não encerrar AEGIS-014 antes da análise do
novo PR, do CI e da decisão formal de aceite.

## Revisão complementar — Detection Boundaries — 2026-12-05

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — 370 testes locais aprovados; PR, CI e aceite pendentes | `docs/architecture/aegis-014-detection-boundaries-2026-12-05.md` |

- Branch: `feature/aegis-014-detection-boundaries`.
- HEAD: `be3d8f4`, base `00d1320`.
- Cinco commits exclusivos e 23 arquivos alterados.
- 17 regras ArchUnit e zero violações configuradas.
- ADR 0004 registrada como PROPOSTA.
- Três observações arquiteturais mantidas.
- Não encerrar a issue antes do aceite formal.

## Revisão complementar — Pipeline Boundaries — 2026-12-05

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — 374 testes locais aprovados; PR, CI e aceite pendentes | `docs/architecture/aegis-014-pipeline-boundaries-2026-12-05.md` |

- Branch: `feature/aegis-014-pipeline-boundaries`.
- Commits: `d51424a`, `dbfa2f8`, `402fa90`.
- 21 regras ArchUnit aprovadas em 57 suítes.
- Auditoria de 77 arquivos Java, zero violações
  configuradas e três observações preservadas.
- Portas para escrita de alertas, importações
  e processamento durável implementadas.
- Repositório JDBC de importações realocado para
  `detection.persistence`, validado localmente.
- ADR 0004 permanece PROPOSTA.
- Issue #14 permanece aberta e PARCIAL.

## Integração PR #48 — AEGIS-014

Data: 2026-12-05.

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — PR #48 integrado, CI aprovado; aceite formal pendente | `docs/architecture/aegis-014-pipeline-boundaries-2026-12-05.md` |

- PR: https://github.com/kayquemigueldev/aegis/pull/48
- Merge commit: `febc719`.
- Cinco commits da feature integrados à `main`.
- Backend CI: SUCCESS.
- OSV-Scanner PR Scan: SUCCESS.
- Validação local: 374 testes e 21 ArchUnit.
- Auditoria: 77 arquivos Java, zero violações
  configuradas, três observações preservadas.
- ADR 0004 permanece PROPOSTA.
- Issue #14 permanece aberta.

O histórico anterior descreve estados anteriores
à integração. Não encerrar a tarefa sem aceite
formal das limitações remanescentes.

## Revisão complementar — Audit Actor Boundary — 2026-12-14

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — refatoração local validada; PR, CI e aceite pendentes | `docs/architecture/aegis-014-audit-actor-boundary-2026-12-14.md` |

- Commit: `a989579`.
- Criadas `SecurityAuditActorPort` e
  `SpringSecurityAuditActorAdapter`.
- Dependência direta de Spring Security removida
  de `SecurityAuditService`.
- 380 testes aprovados em 58 suítes.
- 22 regras ArchUnit aprovadas.
- Auditoria de 79 arquivos Java.
- Zero violações configuradas.
- Três observações estruturais preservadas.
- ADR 0004 continua PROPOSTA.
- AEGIS-015 permanece relacionada aos
  contratos entre módulos.

Não declarar CI remoto aprovado antes da
execução e revisão dos workflows deste PR.
Não encerrar a issue #14 automaticamente.

## Integração PR #51 — AEGIS-014

Data: 2026-12-14.

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — PR #51 integrado; aceite formal pendente | `docs/architecture/aegis-014-audit-actor-boundary-2026-12-14.md` |

- PR: https://github.com/kayquemigueldev/aegis/pull/51
- Merge commit: `bd9d5ff`.
- Dois commits integrados à `main`.
- Backend CI: SUCCESS.
- OSV-Scanner PR Scan: SUCCESS.
- 380 testes locais aprovados.
- 22 regras ArchUnit aprovadas.
- 79 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.
- ADR 0004 permanece PROPOSTA.
- AEGIS-015 permanece relacionada.

Não encerrar a issue #14 sem revisão e
decisão explícita de aceite arquitetural.

## Revisão complementar — Admin Password Hash Boundary — 2026-12-14

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — validação local concluída; PR, CI e aceite pendentes | `docs/architecture/aegis-014-admin-password-hash-boundary-2026-12-14.md` |

- Commit: `740586a`.
- Branch: `feature/aegis-014-admin-password-hash-boundary`.
- Criadas `AdminPasswordHashPort` e
  `SpringSecurityPasswordHashAdapter`.
- Dependência direta de Spring Security removida
  do `AdminUserService`.
- BCrypt com custo 12 preservado.
- 384 testes aprovados em 59 suítes.
- 23 regras ArchUnit aprovadas.
- Auditoria de 81 arquivos Java.
- Zero violações das regras configuradas.
- Três observações estruturais mantidas.
- ADR 0004 permanece PROPOSTA.
- AEGIS-015 permanece relacionada.

CI remoto e aceite formal ainda pendentes.
Não encerrar a issue #14 automaticamente.

## Revisão complementar — Admin Transaction Boundary — 2026-12-14

| ID | Estado | Evidência |
|---|---|---|
| AEGIS-014 | PARCIAL — validação local aprovada; PR, CI e aceite pendentes | `docs/architecture/aegis-014-admin-transaction-boundary-2026-12-14.md` |

- Branch: `feature/aegis-014-admin-transaction-boundary`.
- Commit: `15f7d3b`.
- Criadas `AdminTransactionPort` e
  `SpringAdminTransactionAdapter`.
- `AdminUserService` usa a porta transacional.
- Quatro operações REQUIRED e uma readOnly.
- Auditoria administrativa preservada.
- 390 testes aprovados em 60 suítes.
- 25 regras ArchUnit aprovadas.
- Auditoria de 83 arquivos Java.
- Zero violações configuradas.
- Três observações estruturais preservadas.
- ADR 0004 permanece PROPOSTA.
- AEGIS-015 permanece relacionada.

PR, CI remoto e aceite formal pendentes.
Não encerrar automaticamente a issue #14.

## Revisao complementar — Security Audit Transaction Boundary — 2026-12-19

| ID | Estado | Evidencia |
|---|---|---|
| AEGIS-014 | PARCIAL — validacao local aprovada | `docs/architecture/aegis-014-audit-transaction-boundary-2026-12-19.md` |

Branch: `feature/aegis-014-audit-transaction-boundary`.
Commit: `3998bb8`.

- 397 testes aprovados em 61 suites.
- 26 regras ArchUnit aprovadas.
- Tres testes de integracao transacional aprovados.
- Sete testes unitarios do adaptador aprovados.
- Zero falhas, erros ou testes ignorados.
- 83 arquivos Java auditados.
- Zero violacoes das regras de importacao.
- Tres observacoes estruturais preservadas.
- Zero declaracoes de pacote ausentes.
- Baseline arquitetural atualizado.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
AEGIS-015: revisao de contratos relacionada.
PR, CI remoto e aceite formal: pendentes.

Nao encerrar automaticamente a issue #14.
