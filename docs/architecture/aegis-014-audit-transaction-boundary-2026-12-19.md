# AEGIS-014 — Security Audit Transaction Boundary

Data da validacao local: 2026-12-19.

Branch: `feature/aegis-014-audit-transaction-boundary`.
Base: `6d72558c4f57f1c035c2003f6f7420384896416d`.
Commit: `3998bb8eee6d77578e5344cc5f197b456572f639`.

Estado: PARCIAL.

## 1. Objetivo

Isolar a dependencia direta de SecurityAuditService
em Spring Transaction, preservando a atomicidade
dos registros de auditoria administrativa.

## 2. Implementacao

- AdminTransactionPort recebe a operacao mandatory.
- SpringAdminTransactionAdapter implementa MANDATORY
  utilizando TransactionTemplate.
- SecurityAuditService.record utiliza a porta mandatory.
- SecurityAuditService.findEvents utiliza readOnly.
- Anotacoes Transactional removidas do servico.
- Anotacao Service preservada.
- Validacoes e portas de auditoria preservadas.

## 3. Semantica transacional

A escrita de auditoria exige uma transacao existente.
A consulta utiliza REQUIRED com readOnly.

O adaptador rejeita MANDATORY sem transacao ativa.
Os registros de auditoria participam da transacao
externa e acompanham seu rollback.

## 4. Validacao local

Ambiente PostgreSQL 17 isolado na porta 55436.

Comandos:
- `./mvnw -q clean verify`
- `python3 scripts/audit-architecture.py --check`

Maven exit code: 0.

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

## 5. Evidencias de integracao

AdminTransactionMandatoryIntegrationTest:

- Rejeicao de operacao MANDATORY sem transacao.
- Participacao na transacao externa e rollback.
- Rejeicao de registro de auditoria sem transacao,
  sem persistencia indevida de eventos.

## 6. Limitacoes

SecurityAuditService continua utilizando Service.
Outras dependencias Spring permanecem.
A auditoria estatica nao comprova isolamento absoluto.
A revisao de contratos intermodulares permanece pendente.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
AEGIS-015: revisao de contratos relacionada.
PR, CI remoto e aceite formal: pendentes.

## 7. Proximas verificacoes

1. Publicar a branch e abrir PR.
2. Confirmar Backend CI e OSV-Scanner.
3. Revisar dependencias remanescentes.
4. Registrar aceite arquitetural formal.

Nao encerrar automaticamente a issue #14.
