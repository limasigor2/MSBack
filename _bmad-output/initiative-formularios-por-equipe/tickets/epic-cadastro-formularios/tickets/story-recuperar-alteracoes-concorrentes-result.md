---
title: "Recuperar alterações concorrentes"
ticket: 2
status: built
interactive: true
review: "medium"
baseline_revision: "b7adedbfca0addf505a192cbc36b0d8661235133"
---

## Resumo

A story 1.1 já entregava o ETag no backend e o painel básico de recuperação. Esta story fecha as lacunas abaixo, todas reproduzidas no navegador antes da correção:

- Logout, menu "Pessoas" e recarregamento descartavam a referência sem aviso.
- Um novo conflito sobrescrevia o trabalho reaplicado anterior.
- Uma versão salva com menos seções fazia a edição ser ignorada.
- A referência local ficava recolhida.
- Falha de leitura afirmava que a versão atual estava aberta, e a nova tentativa anunciava "Rascunho salvo".
- A administração não chegava aos formulários de um time ativo (INV-3, defeito vindo da story 1.1; correção aprovada pelo usuário).

## Verification & AC Proof

`E2E` é o script Playwright temporário (Chrome, API real e PostgreSQL 17 descartável), 12/12 cenários aprovados. O script não está no repositório, pois o frontend não tem ferramenta de teste de componentes.

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| E01-REQ-20 | `back/.../forms/FormService.java:111-135` | `FormApiIntegrationTests.java:158` em H2 e PostgreSQL | 10 disputas: um `200` e um `412` em cada; o rascunho fica `DRAFT` com o conteúdo vencedor. O teste falha sem os bloqueios. |
| E01-REQ-21 | `front/src/FormEditor.tsx:365` | E2E "duas abas" | Aviso "O rascunho mudou". |
| E01-REQ-22 | `front/src/FormEditor.tsx:118` | E2E "duas abas" | Conteúdo local visível sem expandir. |
| E01-REQ-23 | `front/src/FormEditor.tsx:341-349` | E2E "duas abas", "menos seções" | Versão salva vira base; a seção ativa continua editável. |
| E01-REQ-24 | `front/src/FormEditor.tsx:351-371` | E2E "duas abas" | Alteração reaplicada é salva. |
| E01-REQ-25 | `back/.../forms/FormService.java:111-135` | E2E "duas abas"; teste concorrente | A aba desatualizada recebe `412`. |
| E01-REQ-26 | `front/src/FormEditor.tsx:365` | E2E "conflitos repetidos" | Três conflitos seguidos repetem a recuperação. |
| E01-REQ-27 | `front/src/FormEditor.tsx:351-363` | E2E "conflitos repetidos" | Cada trabalho reaplicado distinto continua visível. Base sem edição não entra na lista. |
| E01-REQ-42 | `front/src/FormEditor.tsx:351-363` | E2E "persiste após salvar" | Referência permanece após `200`. |
| E01-REQ-44 | `front/src/FormEditor.tsx:441` | E2E "persiste após salvar" | Cancelar mantém; confirmar descarta. |
| E01-REQ-45 | `front/src/FormEditor.tsx:351-363` | E2E "conflitos repetidos" | Referência original preservada. |
| E01-REQ-49 | `front/src/exitGuard.ts:1`; `FormEditor.tsx:217-230`; `App.tsx:99`; `PeopleAdmin.tsx:138` | E2E "voltar", "logout", "menu Pessoas", "recarregar", "durante o salvamento" | Todo caminho de saída iniciado pela pessoa avisa antes. Ver o limite de sessão abaixo. |
| E01-REQ-59 | `front/src/FormEditor.tsx:373-386` | E2E "falha na leitura" (rede abortada) | Conteúdo local permanece. Falha `401` NOT MET: ver abaixo. |
| E01-REQ-60 | `front/src/FormEditor.tsx:373-386` | E2E "falha na leitura" | Nova tentativa carrega a versão atual quando a API volta. |
| INV-1 | `back/.../forms/FormService.java:263` | HTTP real com gerente fora do time | `GET` e `PUT` retornam `403`. |
| INV-3 | `front/src/TeamDetail.tsx:263`; `PeopleAdmin.tsx` | E2E "menu Pessoas" (login admin) | Administração abre o editor de um time ativo e salva. |

Comandos após a última edição de código:

- `back/`: `./mvnw test`: 19/19 em H2 (executado antes da correção de revisão, que só alterou o frontend). `./mvnw test -Dtest=FormApiIntegrationTests` contra PostgreSQL 17: 4/4.
- `front/`: `npm run build` aprovado; `npm test` 11/11; `npm run lint` sem erros, com um aviso preexistente em `TeamDetail.tsx`.
- `git diff --check` aprovado.

## Limite conhecido

A sessão expira em 900 s (`TokenService.java:18`). Na expiração, ou em uma resposta `401`, o app volta ao login e o editor perde o trabalho e as referências sem confirmação. Isso contraria o limite "nem descarta snapshots locais sem confirmação" e E01-REQ-59 no caso `401`. O comportamento é anterior a esta story, lido no código e não exercitado no navegador. O usuário decidiu adiar; registrado em [deferred-work.md](../../../../epic-gestao-de-times-via-api-rest/deferred-work.md).

## Review

Nível `medium`, um revisor independente. Um achado confirmado e corrigido: uma saída tentada durante o salvamento deixava o diálogo citando uma referência inexistente. Nenhum achado rejeitado.

## Code Review

### 2026-12-30

**Code review complete.** 0 `decision-needed`, 0 `patch`, 0 `defer`, 1 rejected.

Medium review, code change / sharded 8 files. Review root: active tree (not cleanroom).

Rejected:
- [back/src/test/java/com/ntr/MSForm/FormApiIntegrationTests.java:173] Shared-pool two-party barrier — Refuted: the targeted test passed normally and with `-XX:ActiveProcessorCount=1`, so the claimed barrier failure did not reproduce on Java 21.
