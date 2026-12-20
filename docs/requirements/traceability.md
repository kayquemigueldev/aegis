# Matriz de rastreabilidade

Roadmap: AEGIS-006, AEGIS-007, AEGIS-008.

| Caso de uso | Requisitos | Tarefas do roadmap |
|---|---|---|
| UC-001 | RF-001 a RF-004 | AEGIS-051 a 069 |
| UC-002 | RF-005 a RF-007 | AEGIS-082 a 103 |
| UC-003 | RF-008 a RF-010 | AEGIS-131 a 145, AEGIS-200 |
| UC-004 | RF-011, RF-012 | AEGIS-250 a 262 |
| UC-005 | RF-013, RF-014 | AEGIS-263 a 271 |
| UC-006 | RF-015, RF-016 | AEGIS-158 a 172 |

## Requisitos transversais

- RNF-001, RNF-002: segurança da plataforma.
- RNF-003, RNF-004, RNF-010: integridade e detecção.
- RNF-005, RNF-006: performance.
- RNF-007, RNF-008, RNF-012: operação.
- RNF-009, RNF-011: arquitetura e manutenção.

## Divergências registradas

1. AEGIS-101 foi usado em mensagens de commit para
   recuperação de eventos de autenticação, embora o
   roadmap o reserve para versão e parâmetros da execução.
2. NET-003 foi usado para falhas de autenticação,
   enquanto AEGIS-106 prevê conexões malsucedidas.

Correção futura exige compatibilidade com dados já
persistidos e testes de migração. Não renomear IDs
existentes silenciosamente.

## Sprint 059 — AEGIS-014

Rastreabilidade arquitetural:

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/sprint-059-aegis-014-review.md` |

Componentes revisados:
- `detection.application`
- `detection.api`
- `detection.persistence`
- `DetectionAlertReadPort`
- `JpaDetectionAlertReadAdapter`
- `ArchitectureRulesTest`

Validação: 324 testes aprovados localmente.
Aceitação formal: pendente da revisão do PR e CI.

As observações e limitações constam
do relatório técnico da Sprint 059.

## Revisão complementar — 2026-12-01

| Requisitos | Roadmap | Evidência atualizada |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-security-boundaries-2026-12-01.md` |

Componentes adicionais revisados:
- `security.api`
- `security.application`
- `security.persistence`
- `AdminUserReadPort`
- `AdminUserWritePort`
- `JdbcAdminUserReadAdapter`
- `JdbcAdminUserWriteAdapter`
- `ArchitectureRulesTest`

Validação local complementar:
340 testes aprovados em 51 suítes,
incluindo 13 testes ArchUnit.

Zero violações arquiteturais detectadas;
três observações estruturais permanecem.

Aceitação formal: pendente do novo PR e CI.

## Revisão complementar — Detection Boundaries — 2026-12-05

| Requisitos vinculados | Roadmap | Evidência complementar |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-detection-boundaries-2026-12-05.md` |

Componentes revisados:
- `detection.api`
- `detection.application`
- `detection.persistence`
- `security.SensorAccessPolicy`
- `observability.ApiExceptionHandler`

Evidência local: 370 testes, 17 ArchUnit e
auditoria de 73 arquivos Java de produção.

A ADR 0004 permanece PROPOSTA.
O vínculo aos requisitos não representa aceite.
A issue AEGIS-014 permanece PARCIAL.

## Revisão complementar — Pipeline Boundaries — 2026-12-05

| Requisitos | Roadmap | Evidência complementar |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-pipeline-boundaries-2026-12-05.md` |

Contratos implementados:
- `DetectionAlertWritePort`
- `ImportRunPort`
- `DurableAuthenticationPersistencePort`
- `JdbcDurableAuthenticationPersistenceAdapter`

Evidência local:
374 testes aprovados em 57 suítes, incluindo
21 regras ArchUnit. Auditoria de 77 arquivos Java,
zero violações configuradas e três observações.

A realocação de `ImportRunRepository` para
`detection.persistence` foi validada localmente.
Contratos entre módulos e dependências Spring
seguem sob revisão. AEGIS-015 permanece relacionada.

Aceite formal da AEGIS-014: pendente.

## Resultado da integração PR #48

Data: 2026-12-05.

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | PR #48 integrado; merge `febc719` |

- PR: https://github.com/kayquemigueldev/aegis/pull/48
- Backend CI e OSV-Scanner PR Scan: SUCCESS.
- 374 testes locais e 21 regras ArchUnit aprovados.
- `DetectionAlertWritePort`, `ImportRunPort` e
  `DurableAuthenticationPersistencePort` integradas.
- `ImportRunRepository` realocado para persistência.
- ADR 0004 continua PROPOSTA.
- AEGIS-015 continua relacionada aos contratos
  entre módulos.

Estado AEGIS-014: PARCIAL.
Decisão de aceite formal: pendente.

## Revisão complementar — Audit Actor Boundary

Data: 2026-12-14.

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-audit-actor-boundary-2026-12-14.md` |

Componentes:
- `SecurityAuditActorPort`.
- `SpringSecurityAuditActorAdapter`.
- `SecurityAuditService`.
- `SpringSecurityAuditActorAdapterTest`.
- `ArchitectureRulesTest`.

Evidência local:
- Commit `a989579`.
- 380 testes em 58 suítes.
- 22 regras ArchUnit aprovadas.
- 79 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
AEGIS-015: revisão de contratos relacionada.
CI remoto e aceite formal: pendentes.

## Resultado da integração PR #51

Data: 2026-12-14.

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | PR #51 integrado; merge `bd9d5ff` |

- PR: https://github.com/kayquemigueldev/aegis/pull/51
- `SecurityAuditActorPort` integrada.
- `SpringSecurityAuditActorAdapter` integrado.
- Backend CI e OSV-Scanner: SUCCESS.
- 380 testes locais e 22 regras ArchUnit.
- Auditoria de 79 arquivos Java.
- Zero violações configuradas.
- Três observações estruturais preservadas.
- ADR 0004 continua PROPOSTA.
- AEGIS-015 mantém revisão de contratos.

AEGIS-014: PARCIAL.
Aceite arquitetural integral: pendente.

## Revisão complementar — Admin Password Hash Boundary

Data: 2026-12-14.

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-admin-password-hash-boundary-2026-12-14.md` |

Componentes revisados:
- `AdminPasswordHashPort`.
- `SpringSecurityPasswordHashAdapter`.
- `AdminUserService`.
- `SpringSecurityPasswordHashAdapterTest`.
- `ArchitectureRulesTest`.

Evidência local:
- Commit `740586a`.
- 384 testes em 59 suítes.
- 23 regras ArchUnit aprovadas.
- 81 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

BCrypt com custo 12 preservado.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
AEGIS-015: revisão de contratos relacionada.
CI remoto e aceite formal: pendentes.

## Revisão complementar — Admin Transaction Boundary

Data: 2026-12-14.

| Requisitos | Roadmap | Evidência |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-admin-transaction-boundary-2026-12-14.md` |

Componentes revisados:
- `AdminTransactionPort`.
- `SpringAdminTransactionAdapter`.
- `AdminUserService`.
- `SpringAdminTransactionAdapterTest`.
- `ArchitectureRulesTest`.

Evidência local:
- Commit `15f7d3b`.
- 390 testes em 60 suítes.
- 25 regras ArchUnit aprovadas.
- 83 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

Quatro operações administrativas REQUIRED
e uma consulta readOnly implementadas.
Testes de rollback aprovados.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
AEGIS-015: revisão de contratos relacionada.
CI remoto e aceite formal: pendentes.

## Revisao complementar — Security Audit Transaction Boundary

Data: 2026-12-19.

| Requisitos | Roadmap | Evidencia |
|---|---|---|
| RNF-009, RNF-011 | AEGIS-014 | `docs/architecture/aegis-014-audit-transaction-boundary-2026-12-19.md` |

Componentes revisados:
- AdminTransactionPort.
- SecurityAuditService.
- SpringAdminTransactionAdapter.
- AdminTransactionMandatoryIntegrationTest.
- SpringAdminTransactionAdapterTest.
- ArchitectureRulesTest.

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
