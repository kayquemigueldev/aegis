# AEGIS-014 — Admin Transaction Boundary

Data da validação local: 2026-12-14.
Issue: https://github.com/kayquemigueldev/aegis/issues/14

Estado: PARCIAL — validação local concluída;
CI remoto, revisão do PR e aceite formal pendentes.

Branch: `feature/aegis-014-admin-transaction-boundary`.
Base: `5382887409810e7f162cc9da8e05cb0429488b0e`.
Commit: `15f7d3b66317c7662f6a2296a2aaa7754a87c1be`.

## 1. Objetivo

Isolar o gerenciamento transacional das operações
administrativas, reduzindo a dependência direta
de `AdminUserService` em Spring Transaction.

Preservar atomicidade das alterações administrativas
e dos respectivos registros de auditoria.

## 2. Implementação

- Criada `AdminTransactionPort` na aplicação.
- Criado `SpringAdminTransactionAdapter`
  na infraestrutura.
- O adaptador utiliza `TransactionTemplate`.
- `AdminUserService` passa a utilizar a porta.
- Removidas as anotações `@Transactional`
  diretamente de `AdminUserService`.
- Mantido `@Service` para registro do componente.
- Quatro operações de escrita usam REQUIRED.
- `listUsers` usa transação readOnly.
- Quatro chamadas de auditoria preservadas.
- Criados quatro testes unitários do adaptador.
- Adicionadas duas regras ArchUnit.
- Baseline arquitetural atualizado.

## 3. Semântica transacional

Operações administrativas:
- `createAnalyst`: REQUIRED.
- `replaceSensors`: REQUIRED.
- `setAnalystEnabled`: REQUIRED.
- `changeOwnPassword`: REQUIRED.
- `listUsers`: REQUIRED com readOnly.

As operações de auditoria permanecem dentro
das transações administrativas.

`SecurityAuditService.record()` continua
utilizando `Propagation.MANDATORY`.

O adaptador utiliza o gerenciador transacional
fornecido pela infraestrutura Spring.

## 4. Validação local

Ambiente:
- Java 21 e Spring Boot 4.1.2.
- PostgreSQL 17 isolado, porta 55436.
- Flyway V1-V10.

Testes focados:
- 59 testes aprovados em nove suítes.
- 25 regras ArchUnit aprovadas.
- Quatro testes unitários do adaptador.
- Testes de rollback de analistas, senhas
  e auditoria aprovados.

Validação completa:
- Comando `./mvnw -q clean verify`.
- 390 testes aprovados em 60 suítes.
- 25 regras ArchUnit aprovadas.
- Zero falhas, erros ou testes ignorados.

Auditoria arquitetural:
- 83 arquivos Java de produção.
- Zero violações das regras configuradas.
- Três observações estruturais preservadas.
- Baseline validado com `--check`.

Esses resultados representam validação local.
A aprovação do CI remoto para esta branch
ainda não foi confirmada.

## 5. Comportamento preservado

Os testes de regressão cobrem:
- Criação administrativa de analistas.
- Persistência dos sensores associados.
- Alteração da senha do administrador.
- Rejeição de senha atual incorreta.
- Registro de eventos de auditoria.
- Rollback de alterações administrativas.
- Rollback de eventos de auditoria.
- Regras de autorização existentes.

Não houve alteração intencional de endpoints
HTTP, schema PostgreSQL ou política BCrypt.

A validação automatizada não substitui
a revisão das fronteiras transacionais.

## 6. Limitações

- `AdminUserService` continua com `@Service`.
- `SecurityAuditService` ainda usa anotações
  Spring para transações e registro.
- Outras classes de aplicação ainda possuem
  dependências diretas de Spring.
- `ImportRunPort` mantém o contrato com
  `ImportReport` do módulo de ingestão.
- AEGIS-015 permanece relacionada à revisão
  de contratos entre módulos.
- Três observações estruturais permanecem.
- A auditoria estática não comprova
  isolamento arquitetural absoluto.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.

## 7. Próximas verificações

1. Revisar o diff da refatoração.
2. Publicar a branch e abrir PR.
3. Confirmar Backend CI e OSV-Scanner.
4. Revisar as dependências remanescentes.
5. Registrar decisão formal de aceite.

Não encerrar automaticamente a issue #14.
