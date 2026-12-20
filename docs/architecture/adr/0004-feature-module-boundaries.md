# ADR 0004 — Fronteiras internas dos módulos AEGIS

Data: 2026-12-05.

Status: PROPOSTA — sujeita à revisão e aceite no PR.

Issue: AEGIS-014.

Branch: `feature/aegis-014-detection-boundaries`.

HEAD de referência: `8b5fec7`.

## 1. Contexto

O AEGIS utiliza uma arquitetura de monólito modular,
com organização por responsabilidade funcional
e separação interna entre interfaces, aplicação,
persistência e domínio.

A auditoria estática atual registra três observações:

1. Interfaces REST dentro de `detection/api`.
2. Adaptadores de persistência dentro de
   `detection/persistence`.
3. Classes de API, aplicação e infraestrutura
   sob a árvore do módulo `security`.

As observações são geradas pela presença das
estruturas de diretórios e não representam,
isoladamente, violações arquiteturais.

## 2. Decisão proposta

Preservar a organização por módulos funcionais,
mantendo as fronteiras internas explícitas.

Não mover classes apenas para eliminar
observações baseadas na localização de pacotes.

A aceitação dessa organização depende de
contratos claros, dependências controladas,
testes de regressão e revisão formal.

### 2.1 Detection API

Manter controladores REST e DTOs HTTP em
`detection/api`.

Responsabilidades:

- Validar entradas HTTP.
- Traduzir autenticação para contexto de aplicação.
- Adaptar respostas e erros ao protocolo HTTP.
- Impedir dependência direta de controladores
  de alertas em persistência.

A API pode depender dos contratos de aplicação
e dos serviços de segurança necessários.

### 2.2 Detection Application

Manter os serviços e contratos de consulta em
`detection/application`.

Responsabilidades:

- Orquestrar consultas.
- Aplicar regras de escopo e autorização.
- Utilizar portas de leitura.
- Não conhecer DTOs HTTP, Spring Data ou
  tipos do Spring Security.

A conversão de `Authentication` para
`DetectionAlertAccessContext` ocorre na API.

O contexto deve ser produzido por código
confiável do servidor, nunca diretamente
a partir de campos controlados pelo cliente.

### 2.3 Detection Persistence

Manter adaptadores e entidades de armazenamento
em `detection/persistence`.

Responsabilidades:

- Implementar contratos de acesso a dados.
- Isolar tecnologias de persistência.
- Converter entidades para modelos de leitura.
- Não expor entidades JPA como respostas públicas.

A aplicação não deve depender de adaptadores
concretos nem de tipos Spring Data.

### 2.4 Security

Manter as responsabilidades de segurança
agrupadas no módulo funcional `security`,
preservando seus subpacotes especializados.

- `security/api`: controladores de segurança.
- `security/application`: serviços e portas.
- `security/persistence`: adaptadores JDBC.
- Raiz de `security`: componentes de integração
  com autenticação e configuração existentes.

O agrupamento funcional não autoriza
dependências arbitrárias entre camadas.

Dependências residuais devem continuar
sujeitas a revisão específica.

## 3. Evidências disponíveis

Na validação local anterior:

- 370 testes aprovados em 57 suítes.
- 17 regras ArchUnit aprovadas.
- Zero falhas, erros ou testes ignorados.
- 73 arquivos Java de produção auditados.
- Zero violações das regras de importação
  atualmente configuradas.
- Três observações estruturais mantidas.
- PostgreSQL 17 isolado e Flyway V1-V10.

Esses resultados são evidência local e não
substituem os checks do GitHub Actions.

## 4. Regras de regressão relevantes

- `detectionApplicationMustNotDependOnHttp`
- `detectionApplicationMustNotDependOnSpringData`
- `detectionApplicationMustNotDependOnSecurityFrameworkOrModule`
- `detectionApplicationMustNotDependOnAdapters`
- `detectionAlertControllerMustNotDependOnPersistence`
- `securityApplicationMustNotDependOnHttpOrApi`
- `securityApplicationMustNotDependOnPersistence`
- `securityApiMustNotDependOnPersistence`

Essas regras protegem dependências específicas;
não comprovam isolamento absoluto entre módulos.

## 5. Consequências

Vantagens:

- Organização funcional consistente.
- Menor necessidade de movimentação de pacotes.
- Contratos internos mais explícitos.
- Proteção automatizada contra regressões
  arquiteturais selecionadas.

Trade-offs:

- API e infraestrutura continuam fisicamente
  dentro de seus módulos funcionais.
- A auditoria continuará mostrando três
  observações estruturais.
- Revisões adicionais ainda serão necessárias
  para fluxos não cobertos pelas regras.

## 6. Limitações

A auditoria baseada em imports não demonstra
todos os fluxos de execução e dependências.

A presença de regras ArchUnit não substitui:

- Revisão manual de dependências.
- Verificação de chamadas HTTP e autorização.
- Análise de contratos e efeitos de persistência.
- Testes de integração.
- Validação do CI e revisão do Pull Request.

Nenhuma das três observações será removida
artificialmente do auditor para aparentar
conformidade superior à verificada.

## 7. Critérios para aceitação

A proposta poderá ser aceita após:

1. Revisão do diff e das fronteiras descritas.
2. Validação dos testes aplicáveis no PR.
3. Aprovação de Backend CI e OSV-Scanner.
4. Revisão dos critérios formais da AEGIS-014.
5. Decisão explícita de aceite.

A criação desta ADR não encerra a AEGIS-014.

## 8. Referências

- `docs/architecture/module-contracts.md`
- `docs/architecture/audit-baseline.md`
- `docs/architecture/adr/0001-modular-monolith.md`
- `docs/architecture/sprint-059-aegis-014-review.md`
- `docs/architecture/aegis-014-security-boundaries-2026-12-01.md`

## 9. Evidência complementar — Pipeline Boundaries

Em 2026-12-05, uma nova revisão local apresentou:

- Três commits: `d51424a`, `dbfa2f8`, `402fa90`.
- 374 testes aprovados em 57 suítes.
- 21 regras ArchUnit aprovadas.
- 77 arquivos Java auditados.
- Zero violações das regras configuradas.
- Três observações estruturais preservadas.

A introdução de portas de persistência reduz
acoplamentos diretos dos pipelines.

Na validação complementar, `ImportRunRepository`
foi realocado para `detection.persistence`, sem
modificações na lógica JDBC. As transações da
orquestração continuam utilizando Spring.

A ADR permanece PROPOSTA e a AEGIS-014 permanece
PARCIAL até revisão do PR e decisão formal de aceite.

Relatório:
`docs/architecture/aegis-014-pipeline-boundaries-2026-12-05.md`.

## 10. Resultado do PR #48

Em 2026-12-05, o PR #48 foi integrado à `main`
pelo merge commit `febc719`.

Backend CI e OSV-Scanner PR Scan concluíram
com sucesso. A evidência local registrou
374 testes, 21 regras ArchUnit e auditoria
de 77 arquivos Java sem violações configuradas.

A integração confirma a entrega dos contratos
de persistência implementados, mas não comprova
isolamento absoluto entre todos os módulos.

As três observações estruturais permanecem.
O uso de Spring na orquestração e a dependência
intermodular de `ImportReport` ainda requerem revisão.

Status da ADR: PROPOSTA.
Status da AEGIS-014: PARCIAL.
Aceite arquitetural integral: pendente.

## 11. Evidência local — Audit Actor Boundary

Data: 2026-12-14.

Commit `a989579` na branch
`feature/aegis-014-audit-actor-boundary`.

A aplicação passa a utilizar a porta
`SecurityAuditActorPort`. A consulta ao contexto
do Spring Security fica no adaptador
`SpringSecurityAuditActorAdapter`.

Validação local:
- 380 testes aprovados em 58 suítes.
- 22 regras ArchUnit aprovadas.
- 79 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

O `AdminUserService` ainda utiliza `PasswordEncoder`.
A orquestração de outros componentes continua
utilizando Spring. Os contratos entre módulos
permanecem sob revisão, também na AEGIS-015.

CI remoto, revisão do PR e aceite formal
desta mudança ainda estão pendentes.

Status da ADR: PROPOSTA.
Status da AEGIS-014: PARCIAL.

Relatório:
`docs/architecture/aegis-014-audit-actor-boundary-2026-12-14.md`.

## 12. Integração do PR #51

Data: 2026-12-14.

PR #51 integrado na `main` pelo merge commit
`bd9d5ff2c211390fea9bfcc2d58f53c8934cce6c`.

Os commits `a989579` e `ee26c47` foram integrados.

Backend CI e OSV-Scanner PR Scan: SUCCESS.

Validação local anterior:
- 380 testes em 58 suítes.
- 22 regras ArchUnit aprovadas.
- 79 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

A integração confirma a entrega da porta
`SecurityAuditActorPort` e do adaptador
`SpringSecurityAuditActorAdapter`.

Dependências Spring remanescentes e contratos
intermodulares seguem sob revisão.

Status da ADR: PROPOSTA.
Status da AEGIS-014: PARCIAL.
Aceite formal: pendente.

## 13. Evidência local — Admin Password Hash Boundary

Data: 2026-12-14.

Commit `740586a` na branch
`feature/aegis-014-admin-password-hash-boundary`.

A dependência direta de `AdminUserService` em
`PasswordEncoder` foi substituída por
`AdminPasswordHashPort`.

O adaptador `SpringSecurityPasswordHashAdapter`
permanece responsável pela integração com
Spring Security.

A configuração BCrypt com custo 12 foi preservada.

Validação local:
- 384 testes aprovados em 59 suítes.
- 23 regras ArchUnit aprovadas.
- 81 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

As referências históricas anteriores ao uso
direto de `PasswordEncoder` descrevem o estado
anterior a esta refatoração.

Anotações Spring na aplicação e contratos
intermodulares continuam sob revisão.

Status da ADR: PROPOSTA.
Status da AEGIS-014: PARCIAL.
Aceite formal: pendente.

Relatório:
`docs/architecture/aegis-014-admin-password-hash-boundary-2026-12-14.md`.

## 14. Evidência local — Admin Transaction Boundary

Data: 2026-12-14.

Commit `15f7d3b` na branch
`feature/aegis-014-admin-transaction-boundary`.

A dependência direta de `AdminUserService`
em Spring Transaction foi substituída por
`AdminTransactionPort`.

A implementação com `TransactionTemplate`
fica em `SpringAdminTransactionAdapter`.

Quatro operações administrativas usam REQUIRED.
A consulta de usuários usa readOnly.
As chamadas de auditoria permanecem
dentro das operações transacionais.

Validação local:
- 390 testes aprovados em 60 suítes.
- 25 regras ArchUnit aprovadas.
- 83 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.
- Testes de rollback aprovados.

`AdminUserService` ainda usa `@Service`.
Outras dependências Spring permanecem.
A revisão de contratos intermodulares
continua relacionada à AEGIS-015.

Status da ADR: PROPOSTA.
Status da AEGIS-014: PARCIAL.
CI remoto e aceite formal: pendentes.

Relatório:
`docs/architecture/aegis-014-admin-transaction-boundary-2026-12-14.md`.

## 15. Evidencia local — Security Audit Transaction Boundary

Data: 2026-12-19.

Commit `3998bb8` na branch `feature/aegis-014-audit-transaction-boundary`.

SecurityAuditService passa a utilizar AdminTransactionPort.
A escrita utiliza MANDATORY e a consulta utiliza readOnly.
A implementacao transacional permanece na infraestrutura.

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

Relatorio: `docs/architecture/aegis-014-audit-transaction-boundary-2026-12-19.md`.
