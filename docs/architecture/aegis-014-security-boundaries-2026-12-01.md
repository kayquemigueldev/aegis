# AEGIS-014 — Revisão complementar de Security Boundaries

Data: 2026-12-01.

Issue: https://github.com/kayquemigueldev/aegis/issues/14

Branch: `feature/aegis-014-security-boundaries`

HEAD validado: `b87e816`.

Estado: **PARCIAL — aguardando novo PR, CI e aceite formal**.

## Contexto

Esta revisão complementa a Sprint 059 sem substituir seu
histórico, suas evidências ou seus critérios de aceite.

O PR #45 da Sprint 059 foi integrado à `main`,
conforme atualização registrada na issue AEGIS-014.

A nova branch parte da base integrada e contém
36 commits exclusivos e alterações em 26 arquivos.

## Evolução das fronteiras

- Controladores administrativos e de auditoria separados
  no pacote `security.api`.
- Serviços de aplicação organizados em
  `security.application`.
- Adaptadores JDBC de leitura e escrita organizados em
  `security.persistence`.
- Contratos de leitura e escrita representados por portas.
- Modelos de aplicação separados das respostas HTTP.
- Exceções de negócio `AdminUserException` utilizadas
  para preservar os contratos de erro.
- `findUser` retorna `Optional<AdminUserView>`.
- `activeAdminPasswordHash` retorna `Optional<String>`.
- Ausência de usuário convertida em `NOT_FOUND`
  pela aplicação.
- Ausência de administrador ativo convertida em
  `FORBIDDEN` pela aplicação.
- Conflitos de chave duplicada tratados no adaptador JDBC.
- Removidas dependências de `org.springframework.dao`
  dos oito arquivos Java de `security.application`.
- Incluídos testes de regressão para administrador
  inexistente e desativado.
- Regra ArchUnit adicionada para impedir dependências
  de Spring DAO em `security.application`.

## Evidências de validação local

Data: 2026-12-01.

Execução: `./mvnw -q clean test`.

Ambiente:
- Java 21.
- Spring Boot 4.1.2.
- PostgreSQL 17.11 em contêiner isolado.
- Flyway V1–V10.

Resultados:
- 340 testes aprovados em 51 suítes.
- Zero falhas, erros e testes ignorados.
- 13 testes ArchUnit aprovados.

Auditoria: `python3 scripts/audit-architecture.py --check`.

Resultados:
- 67 arquivos Java de produção auditados.
- Zero violações das regras configuradas.
- Três observações arquiteturais.
- Zero declarações de pacote ausentes.
- Baseline arquitetural atualizado.

Essas evidências demonstram o resultado local,
não a aprovação do CI de um novo Pull Request.

## Limitações e ressalvas

- As três observações estruturais permanecem
  registradas no baseline.
- A organização de `detection.api` e
  `detection.persistence` continua sujeita à
  revisão arquitetural.
- A separação de `security` em subpacotes não
  comprova desacoplamento integral do monólito.
- Dependências e contratos de outros módulos
  exigem análise específica.
- A auditoria estática não comprova todos os
  fluxos de execução, reflexão e comportamento.
- A validação local não substitui revisão formal.

## Situação no GitHub

- PR #45: integração histórica da Sprint 059.
- Nova branch `feature/aegis-014-security-boundaries`:
  sem upstream configurado na inspeção local.
- Push da nova branch: não realizado nesta revisão.
- Novo Pull Request: ainda não criado.
- CI do novo Pull Request: ainda não verificado.

## Critérios de aceite e próximas ações

A issue AEGIS-014 exige correspondência ao escopo,
artefatos vinculados, evidências e limitações,
testes aplicáveis e rastreabilidade no backlog.

A implementação local apresenta evidências para
esses critérios, mas a aceitação permanece pendente.

Próximas ações:
1. Revisar o diff e o escopo final.
2. Publicar a branch no repositório remoto.
3. Abrir um Pull Request para `main`.
4. Confirmar Backend CI e OSV-Scanner.
5. Revisar limitações e critérios de aceite.
6. Decidir formalmente sobre a issue AEGIS-014.

**Não encerrar automaticamente a issue.**
