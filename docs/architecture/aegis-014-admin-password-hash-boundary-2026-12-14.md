# AEGIS-014 — Admin Password Hash Boundary

Data da validação local: 2026-12-14.
Issue: https://github.com/kayquemigueldev/aegis/issues/14

Estado: PARCIAL — validação local concluída;
PR, CI remoto e aceite formal pendentes.

Branch: `feature/aegis-014-admin-password-hash-boundary`.
Base: `89e88bd654ec19cac849795906a29baf99a5180f`.
Commit: `740586a03ae35983619c91079fefa07c1cb4d494`.

## 1. Objetivo

Remover a dependência direta do `AdminUserService`
em relação ao `PasswordEncoder` do Spring Security,
preservando a política de hashing e a verificação
de senhas existentes.

## 2. Implementação

- Criada `AdminPasswordHashPort` na aplicação,
  com operações `encode` e `matches`.
- Criado `SpringSecurityPasswordHashAdapter`
  no pacote `security.infrastructure`.
- `AdminUserService` passou a depender da porta.
- O adaptador delega ao `PasswordEncoder` existente.
- A configuração BCrypt com custo 12 foi preservada.
- As anotações transacionais existentes foram
  preservadas nesta refatoração.
- Criados três testes unitários do adaptador.
- Adicionada regra ArchUnit para impedir dependência
  direta do `AdminUserService` em Spring Security.
- Atualizado o inventário arquitetural.

## 3. Validação local

Ambiente:
- Java 21 e Spring Boot 4.1.2.
- PostgreSQL 17 isolado, porta 55436.
- Flyway V1-V10 validado.

Testes focados:
- Oito suítes executadas.
- 53 testes aprovados.
- 23 regras ArchUnit aprovadas.
- Três testes do novo adaptador aprovados.

Validação completa:
- Comando `./mvnw -q clean verify`.
- 384 testes aprovados em 59 suítes.
- 23 regras ArchUnit aprovadas.
- Zero falhas, erros ou testes ignorados.

Auditoria:
- 81 arquivos Java de produção.
- Zero violações das regras configuradas.
- Três observações estruturais preservadas.
- Baseline atualizado e validado com `--check`.

Esses resultados são evidências locais.
Os checks do GitHub ainda não foram verificados
para esta nova branch.

## 4. Comportamento preservado

A refatoração mantém o `PasswordEncoder` usado
pelo sistema através do adaptador.

A configuração BCrypt com custo 12 permanece
na infraestrutura de autenticação.

Os testes de regressão cobrem:
- Criação de analistas e armazenamento de senhas.
- Alteração da senha do administrador.
- Rejeição de senha atual incorreta.
- Restrições de acesso administrativo.
- Rollback e registro de auditoria.
- Regras arquiteturais do módulo.

Não houve alteração intencional de endpoints HTTP,
schema PostgreSQL ou política de autenticação.

## 5. Limitações remanescentes

- Classes da aplicação ainda utilizam anotações
  Spring, incluindo serviços e transações.
- `ImportRunPort` continua utilizando
  `ImportReport` do módulo de ingestão.
- A revisão de contratos entre módulos também
  permanece relacionada à AEGIS-015.
- Três observações estruturais persistem.
- A auditoria de imports não demonstra isolamento
  absoluto nem todos os fluxos em runtime.
- ADR 0004 permanece PROPOSTA.
- AEGIS-014 permanece PARCIAL.
- A issue #14 não deve ser encerrada sem aceite formal.

## 6. Próximas verificações

1. Revisar o diff completo da refatoração.
2. Publicar a branch e abrir PR.
3. Confirmar Backend CI e OSV-Scanner PR Scan.
4. Revisar dependências arquiteturais restantes.
5. Registrar decisão explícita de aceite.

A aprovação local não substitui revisão do PR
nem constitui aceite integral da AEGIS-014.
