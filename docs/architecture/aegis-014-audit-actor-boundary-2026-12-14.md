# AEGIS-014 — Security Audit Actor Boundary

Data da validação local: 2026-12-14.
Issue: https://github.com/kayquemigueldev/aegis/issues/14

Estado: PARCIAL — validação local concluída;
PR, CI remoto e aceite formal pendentes.

Branch: `feature/aegis-014-audit-actor-boundary`.
Base: `198371b9c7dbbe6544441b969ec1c6f96066dbe1`.
Commit: `a989579bce765183e7efa0bec22d678df85a6601`.

## 1. Objetivo

Remover a dependência direta de Spring Security
do `SecurityAuditService`, preservando as
regras de autorização e o registro de auditoria.

## 2. Implementação

- Criada `SecurityAuditActorPort` na aplicação.
- Criado `SpringSecurityAuditActorAdapter`
  no pacote `security.infrastructure`.
- `SecurityAuditService` passa a utilizar a porta.
- Consulta ao `SecurityContextHolder` fica
  concentrada no adaptador.
- Verificação de autenticação e `ROLE_ADMIN`
  preservada.
- Nome do administrador responsável preservado
  no registro de auditoria.
- Anotações transacionais existentes preservadas.
- Criados cinco testes unitários do adaptador.
- Adicionada regra ArchUnit para impedir nova
  dependência direta de Spring Security
  no `SecurityAuditService`.

## 3. Validação local

Ambiente:
- Java 21 e Spring Boot 4.1.2.
- PostgreSQL 17 isolado, porta 55436.
- Flyway V1-V10.

Testes focados:
- Sete suítes.
- 49 testes aprovados.
- 22 regras ArchUnit aprovadas.
- Cinco testes unitários do novo adaptador.
- Zero falhas, erros ou testes ignorados.

Validação completa:
- Comando `./mvnw -q clean verify`.
- 380 testes em 58 suítes.
- 22 regras ArchUnit aprovadas.
- Zero falhas, erros ou testes ignorados.

Auditoria:
- 79 arquivos Java de produção.
- Zero violações das regras configuradas.
- Três observações estruturais preservadas.
- Baseline arquitetural atualizado e validado.

As evidências são locais e não substituem
a validação dos workflows do GitHub.

## 4. Comportamento preservado

Os testes existentes cobrem:
- Identificação do administrador autenticado.
- Registro de eventos de auditoria.
- Autorização dos endpoints administrativos.
- Operações administrativas.
- Rollback de auditoria e operações relacionadas.

Não houve alteração intencional do contrato HTTP,
do esquema PostgreSQL ou da lógica de transações.

## 5. Limitações

- `AdminUserService` continua utilizando
  `PasswordEncoder` do Spring Security.
- Outras classes de aplicação ainda utilizam
  anotações Spring para serviços e transações.
- `ImportRunPort` continua usando `ImportReport`
  do módulo de ingestão.
- A revisão completa dos contratos entre módulos
  permanece relacionada à AEGIS-015.
- Três observações estruturais permanecem.
- A auditoria estática não prova isolamento
  absoluto nem todos os fluxos de execução.
- ADR 0004 continua PROPOSTA.
- CI remoto e revisão do PR desta alteração
  ainda não foram confirmados.

## 6. Próximas verificações

1. Revisar o diff da nova refatoração.
2. Publicar a branch e abrir PR.
3. Confirmar Backend CI e OSV-Scanner PR Scan.
4. Revisar as limitações da ADR 0004.
5. Registrar decisão formal sobre a AEGIS-014.

A existência dos testes e do commit não constitui
aceite arquitetural integral. Não encerrar a issue
#14 automaticamente.

## 7. Integração do PR #51 — 2026-12-14

PR: https://github.com/kayquemigueldev/aegis/pull/51

- Estado: MERGED na `main`.
- Merge commit:
  `bd9d5ff2c211390fea9bfcc2d58f53c8934cce6c`.
- Dois commits da branch integrados.
- Dez arquivos alterados no PR.
- Backend CI: SUCCESS.
- OSV-Scanner PR Scan: SUCCESS.
- Code scanning: resultado neutro.
- Nenhum conflito com a branch base.
- `main` local sincronizada após o merge.

Evidências locais anteriores:
- 380 testes aprovados em 58 suítes.
- 22 regras ArchUnit aprovadas.
- 79 arquivos Java auditados.
- Zero violações configuradas.
- Três observações estruturais preservadas.

As referências anteriores a CI e PR pendentes
descrevem o estado anterior ao merge.

Limitações remanescentes:
- `AdminUserService` ainda utiliza `PasswordEncoder`.
- Parte da orquestração ainda depende de Spring.
- `ImportRunPort` usa `ImportReport` da ingestão.
- Contratos entre módulos seguem em revisão,
  também na AEGIS-015.
- Três observações estruturais preservadas.
- Auditoria de imports não prova isolamento total.

ADR 0004: PROPOSTA.
AEGIS-014: PARCIAL.
Issue #14: permanece aberta.

A integração não representa aceite arquitetural
integral da AEGIS-014.
