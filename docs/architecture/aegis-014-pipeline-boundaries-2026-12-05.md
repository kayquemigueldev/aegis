# AEGIS-014 — Pipeline Persistence Boundaries

Data da validação local: 2026-12-05.
Issue: https://github.com/kayquemigueldev/aegis/issues/14

Estado: PARCIAL — PR #48 integrado; aceite arquitetural formal pendente.

Branch: `feature/aegis-014-pipeline-boundaries`.
Base: `e470336`.
HEAD da validação anterior: `402fa90`.
Base da realocação: `355871b`.
A realocação foi validada localmente antes de seu commit.

## 1. Objetivo

Reduzir dependências diretas de persistência nos
pipelines de detecção, preservando o comportamento
de importação, detecção e recuperação durável.

## 2. Implementações

### Escrita de alertas

Commit: `d51424a`.

- Criada `DetectionAlertWritePort`.
- `DetectionAlertService` implementa a porta.
- Pipelines Suricata e Authentication passam a
  depender do contrato de aplicação.
- Transações de persistência preservadas.

### Controle de importações

Commit: `dbfa2f8`.

- Criada `ImportRunPort`.
- `ImportRunRepository` implementa o contrato.
- `SuricataDetectionPipeline` utiliza a porta.
- Idempotência e recuperação verificadas por testes.
- SQL original e comportamento transacional preservados.
- `ImportRunRepository` realocado para
  `detection.persistence` em validação complementar.

### Autenticação durável

Commit: `402fa90`.

- Criada `DurableAuthenticationPersistencePort`.
- Criado `JdbcDurableAuthenticationPersistenceAdapter`.
- `DurableAuthenticationProcessor` deixa de depender
  diretamente de JDBC e serviços de persistência.
- A chave do advisory lock permanece `4101003L`.
- Mantidas as duas operações transacionais existentes.
- Replay, confirmação e recuperação verificados
  pelos testes aplicáveis.

## 3. Evidências locais

Ambiente:
- Java 21 e Spring Boot 4.1.2.
- PostgreSQL 17 de teste, porta 55436.
- Flyway V1-V10.

Validação:
- `./mvnw -q clean verify`.
- 374 testes em 57 suítes.
- 21 regras ArchUnit aprovadas.
- Zero falhas, erros ou testes ignorados.

Auditoria:
- `python3 scripts/audit-architecture.py --check`.
- 77 arquivos Java de produção.
- Zero violações das regras configuradas.
- Três observações estruturais preservadas.
- Baseline arquitetural validada.

As validações acima foram locais. Não constituem
evidência de CI remoto nem de reprodução em outro
ambiente.

## 4. Limitações remanescentes

- A realocação do repositório JDBC foi validada
  localmente; CI remoto e revisão do Pull Request
  continuam pendentes.
- `ImportRunPort` utiliza o contrato `ImportReport`
  do módulo de ingestão; revisar também na AEGIS-015.
- A orquestração ainda utiliza componentes Spring.
- As regras configuradas não comprovam isolamento
  absoluto entre todas as classes.
- As três observações estruturais do baseline
  permanecem intencionais e sob revisão.
- A ADR 0004 permanece PROPOSTA.
- CI, revisão do PR e aceite formal estão pendentes.

## 5. Próximos critérios

1. Revisar o diff completo contra `main`.
2. Confirmar a realocação de `ImportRunRepository`
   durante a revisão do Pull Request.
3. Publicar a branch e abrir PR vinculado à issue #14.
4. Confirmar Backend CI e OSV-Scanner PR Scan.
5. Revisar a ADR 0004 e as limitações restantes.
6. Atualizar o aceite formal na issue, backlog
   e rastreabilidade.

Não encerrar automaticamente a AEGIS-014.

## 6. Referências

- `docs/architecture/adr/0004-feature-module-boundaries.md`
- `docs/architecture/module-contracts.md`
- `docs/architecture/audit-baseline.md`
- `docs/project/backlog.md`
- `docs/requirements/traceability.md`

## 7. Integração do PR #48 — 2026-12-05

PR: https://github.com/kayquemigueldev/aegis/pull/48

- Estado: MERGED na `main`.
- Merge commit: `febc7193431d04240d62fcda29f845fcbfc645c9`.
- HEAD da feature: `baa11125e8f847a7498bab54642bcc51def01752`.
- Cinco commits integrados e 16 arquivos alterados.
- Backend CI do PR: SUCCESS.
- OSV-Scanner PR Scan: SUCCESS.
- Resultado de code scanning exibido como NEUTRAL.
- Sem conflitos com a branch de destino.
- `main` local sincronizada após a integração.

Evidências locais anteriores:
374 testes em 57 suítes, incluindo 21 regras ArchUnit,
zero falhas, erros ou ignorados. Auditoria de 77
arquivos Java, sem violações configuradas e com
três observações estruturais preservadas.

Os registros de CI e PR pendentes nas seções anteriores
correspondem ao momento anterior à integração.

Limitações ainda abertas:
- Contrato `ImportRunPort` associado a `ImportReport`
  do módulo de ingestão.
- Uso de componentes Spring na orquestração.
- Cobertura arquitetural limitada às regras existentes.
- Três observações estruturais preservadas.
- ADR 0004 ainda PROPOSTA.

A integração do PR não constitui aceite integral
da AEGIS-014. A issue #14 permanece aberta e PARCIAL.
