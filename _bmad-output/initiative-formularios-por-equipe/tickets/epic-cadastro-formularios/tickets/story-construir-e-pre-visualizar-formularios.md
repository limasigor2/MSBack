---
tracker_id: ""
id: 1
type: story
title: "Construir e pré-visualizar formulários"
parent: "epic-cadastro-formularios"
covers: ["E01-REQ-01", "E01-REQ-02", "E01-REQ-03", "E01-REQ-04", "E01-REQ-05", "E01-REQ-06", "E01-REQ-07", "E01-REQ-08", "E01-REQ-09", "E01-REQ-10", "E01-REQ-11", "E01-REQ-12", "E01-REQ-13", "E01-REQ-14", "E01-REQ-15", "E01-REQ-16", "E01-REQ-17", "E01-REQ-18", "E01-REQ-19", "E01-REQ-28", "E01-REQ-36", "E01-REQ-37", "E01-REQ-38", "E01-REQ-39", "E01-REQ-40", "E01-REQ-41", "E01-REQ-46", "E01-REQ-47", "E01-REQ-48", "E01-REQ-50", "E01-REQ-51", "E01-REQ-52", "E01-REQ-53", "E01-REQ-54", "E01-REQ-55", "E01-REQ-56", "E01-REQ-57", "E01-REQ-61", "E01-REQ-62", "E01-REQ-63", "E01-REQ-64"]
okrs: ["OKR-1"]
invariants: ["INV-1", "INV-3", "INV-8"]
context:
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/epic-cadastro-formularios.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html"
after: []
refined: true
hitl: false
risk: high
---

# Construir e pré-visualizar formulários

## Description

Gerentes e administração criam, editam, salvam e pré-visualizam rascunhos no escopo de equipe autorizado, com gravações condicionais no servidor. A primeira entrega permite concluir o cenário de cinco seções e seis tipos de pergunta sem publicar o formulário.

## Requirements

- **E01-REQ-01 — Equipes do gerente:** WHEN um gerente cria ou consulta formulários, o sistema shall permitir operações somente nas equipes que ele gerencia.
- **E01-REQ-02 — Equipes da administração:** WHEN uma pessoa administradora acessa formulários, o sistema shall permitir acesso às equipes existentes.
- **E01-REQ-03 — Entrada por equipe:** WHEN uma pessoa autorizada acessa o detalhe de uma equipe, o sistema shall oferecer acesso à lista de formulários dessa equipe.
- **E01-REQ-04 — Formulário novo:** WHEN uma pessoa cria um formulário, o editor shall iniciar um rascunho com uma seção e uma pergunta em branco não obrigatória.
- **E01-REQ-05 — Primeiro salvamento:** WHEN uma pessoa salva um formulário novo, o sistema shall incluí-lo na lista da equipe.
- **E01-REQ-06 — Rascunho sem título:** IF um rascunho salvo não tiver título, THEN o sistema shall apresentá-lo na lista como “Sem título”.
- **E01-REQ-07 — Título:** WHEN uma pessoa edita um formulário, o editor shall permitir alterar seu título.
- **E01-REQ-08 — Descrição:** WHEN uma pessoa edita um formulário, o editor shall permitir alterar sua descrição.
- **E01-REQ-09 — Adicionar seção:** WHEN uma pessoa edita um formulário, o editor shall permitir adicionar seções.
- **E01-REQ-10 — Adicionar pergunta:** WHEN uma pessoa edita uma seção, o editor shall permitir adicionar perguntas a ela.
- **E01-REQ-11 — Tipos de pergunta:** WHEN uma pessoa configura uma pergunta, o editor shall oferecer múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre.
- **E01-REQ-12 — Obrigatoriedade:** WHEN uma pessoa configura uma pergunta, o editor shall permitir defini-la como obrigatória ou opcional.
- **E01-REQ-13 — Alternativas:** WHEN uma pessoa configura uma pergunta de escolha, o editor shall permitir definir suas alternativas.
- **E01-REQ-14 — Imagem no enunciado:** WHEN uma pessoa configura o enunciado, o editor shall permitir incluir imagem JPEG ou PNG.
- **E01-REQ-15 — Escalas:** WHEN uma pessoa configura estrelas ou severidade, o editor shall permitir editar os rótulos dos valores de 1 a 5.
- **E01-REQ-16 — Severidade inicial:** WHEN uma pessoa cria uma pergunta de severidade, o editor shall iniciar os valores 1 a 5 com os rótulos leve, menor, média, maior e extrema, respectivamente.
- **E01-REQ-17 — Salvamento explícito:** WHEN uma pessoa altera um rascunho, o sistema shall salvar as alterações somente após uma ação explícita da pessoa.
- **E01-REQ-18 — Prévia:** WHEN uma pessoa solicita a prévia, o sistema shall apresentar o título, a descrição, as seções e as perguntas do formulário.
- **E01-REQ-19 — Rascunho incompleto:** IF um rascunho estiver incompleto, THEN o sistema shall permitir sua prévia e apresentar um aviso.
- **E01-REQ-28 — Falha de salvamento:** IF o salvamento falhar, THEN o editor shall manter os dados na tela.
- **E01-REQ-36 (OKR-1) — Cenário mínimo:** WHEN cada participante conclui o cenário de avaliação, a avaliação shall registrar a conclusão individual de um formulário de cinco seções com todos os tipos de pergunta por cada um dos 3 a 5 participantes, com ajuda permitida.
- **E01-REQ-37 — Salvar sem título:** IF um rascunho não tiver título, THEN o sistema shall permitir salvá-lo.
- **E01-REQ-38 — Saída com alterações:** WHEN uma pessoa tenta sair com alterações não salvas, o editor shall oferecer salvar, descartar ou continuar editando.
- **E01-REQ-39 — Preservação na falha de saída:** IF o salvamento solicitado ao sair falhar, THEN o editor shall manter a pessoa no editor.
- **E01-REQ-40 — Erro de carregamento:** IF o carregamento de equipes, formulários ou rascunho falhar, THEN o sistema shall informar a falha em vez de apresentar uma lista vazia.
- **E01-REQ-41 — Ordenação acessível:** WHEN uma pessoa ordena seções ou perguntas, o editor shall oferecer controles utilizáveis por teclado.
- **E01-REQ-46 — Resposta de imagem:** WHEN uma pessoa configura uma pergunta de imagem, o editor shall permitir definir uma resposta por imagem JPEG ou PNG.
- **E01-REQ-47 — Prévia de múltipla escolha:** WHEN uma pessoa responde uma pergunta de múltipla escolha na prévia, a prévia shall permitir selecionar qualquer quantidade de alternativas.
- **E01-REQ-48 — Antes do primeiro salvamento:** IF uma pessoa ainda não salvou um formulário novo, THEN o sistema shall mantê-lo fora da lista da equipe.
- **E01-REQ-50 — Remover seção:** WHEN uma pessoa edita um formulário, o editor shall permitir remover seções.
- **E01-REQ-51 — Ordenar seções:** WHEN uma pessoa edita um formulário, o editor shall permitir ordenar seções.
- **E01-REQ-52 — Remover pergunta:** WHEN uma pessoa edita uma seção, o editor shall permitir remover perguntas dela.
- **E01-REQ-53 — Ordenar perguntas:** WHEN uma pessoa edita uma seção, o editor shall permitir ordenar suas perguntas.
- **E01-REQ-54 — Ordenar alternativas:** WHEN uma pessoa edita uma pergunta de escolha, o editor shall permitir ordenar suas alternativas.
- **E01-REQ-55 — Prévia sem salvar:** WHEN uma pessoa abre a prévia, o sistema shall manter o rascunho sem salvá-lo.
- **E01-REQ-56 — Prévia sem publicar:** WHEN uma pessoa abre a prévia, o sistema shall manter o formulário sem publicá-lo.
- **E01-REQ-57 — Nova tentativa de salvamento:** IF o salvamento falhar, THEN o editor shall permitir uma nova tentativa.
- **E01-REQ-61 — Salvar rascunho incompleto:** WHEN uma pessoa salva um rascunho incompleto, o sistema shall permitir o salvamento.
- **E01-REQ-62 — Indicação de alterações:** IF houver alterações não salvas, THEN o editor shall indicar que existem alterações pendentes.
- **E01-REQ-63 — Acesso negado:** IF o acesso à equipe for negado, THEN o sistema shall informar que a equipe não está disponível para a sessão.
- **E01-REQ-64 — Persistência do rascunho:** WHEN o sistema conclui o salvamento, o sistema shall manter as alterações do rascunho disponíveis para consulta posterior.
- **AD-2 — Gravação condicional:** WHEN o editor cria ou atualiza um rascunho, o backend shall exigir uma pré-condição válida e aplicar a gravação atomicamente.

## Invariants & Boundaries

- Binding invariants: `INV-1` — Formulários do gerente; `INV-3` — Acesso da administração; `INV-8` — Publicação explícita.
- Must not change: a prévia não salva nem publica; publicação, download e respostas permanecem fora desta primeira entrega.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-01–E01-REQ-03, E01-REQ-63 | Manager of team A, manager of team B, administrator, and employee attempt list/read/create | Each manager sees only authorized team forms; admin can access every team; team detail links to its forms; employee and out-of-scope manager are denied without form data | Integration test against list/read/create API with distinct identities |
| E01-REQ-04–E01-REQ-16, E01-REQ-46, E01-REQ-50–E01-REQ-54 | Create and edit a five-section form using every question type, required/optional state, alternatives, images, and scales | Saved draft retains values and ordering; JPEG and PNG are accepted for prompt and answer images; severity defaults are present | API integration test plus browser journey |
| User decision, image limit | Upload a JPEG and PNG at 1 MiB (1,048,576 bytes) and one byte above the limit | Valid images are preserved; an oversized image is rejected without discarding editor content | API integration test at the confirmed 1 MiB limit |
| Architecture AD-1 inactive team | Authorized manager/admin lists and reads an inactive team's forms, then attempts create/update; unauthorized user repeats read | Authorized reads succeed; writes return `403 team_inactive` and preserve local work; unauthorized access reveals no form data | API integration test and browser state test |
| Architecture AD-2 conditional write | Create without a precondition, update without `If-Match`, and race two valid conditional writes | Invalid/missing preconditions are rejected; concurrent stale writes cannot replace a newer draft | API integration test against PostgreSQL |
| E01-REQ-05, E01-REQ-06, E01-REQ-37, E01-REQ-48, E01-REQ-61, E01-REQ-64 | Save an untitled and incomplete draft, reload the list, then reopen it | It appears only after first save as “Sem título” and persisted draft content is unchanged | API and UI integration test |
| E01-REQ-17, E01-REQ-28, E01-REQ-38, E01-REQ-39, E01-REQ-57, E01-REQ-62 | Edit, save, force a save failure, retry, and attempt to leave with pending changes | Save is explicit; pending state is visible; failures retain data; exit offers save/discard/continue and failed exit-save keeps editor open | Browser test with controlled API failure |
| E01-REQ-18, E01-REQ-19, E01-REQ-47, E01-REQ-55, E01-REQ-56 | Preview incomplete and complete drafts, including multiple choice | Preview shows form content and warning when incomplete; selection allows any number; preview triggers neither save nor publish | Browser test and request-spy assertion |
| E01-REQ-40, E01-REQ-41 | Fail team/form/draft loading and reorder sections/questions using keyboard | Explicit load error is shown; keyboard controls change and persist order | Browser accessibility test |
| E01-REQ-36 (OKR-1) | 3–5 managers/admins complete the prescribed five-section scenario | Every participant's completion is recorded; all complete with help allowed | Observed acceptance session and completion record |
| Architecture AD-2 lost response | Lose the response to the first conditional save, then retry with the same form ID | The saved draft appears once and the client does not report success until it verifies the saved document | API integration test with response loss |

Verify: With seeded manager, administrator, and employee accounts, create a five-section form containing all six types, save it, reload it, preview it, and confirm the draft remains unpublished and accessible only to authorized users.

## References

- parent — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/epic-cadastro-formularios.md`, Requirements.
- architecture — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md`, AD-1 and AD-2.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md#key-flows`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md#state-patterns`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md#accessibility-floor`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html`.

## Notes

- Decision: Em 2026-12-30, o usuário definiu JPEG e PNG como formatos aceitos para imagens no enunciado e na resposta.
- Decision: Em 2026-12-30, o limite máximo por imagem é 1 MiB (1.048.576 bytes), substituindo a hipótese decimal do documento de arquitetura.
