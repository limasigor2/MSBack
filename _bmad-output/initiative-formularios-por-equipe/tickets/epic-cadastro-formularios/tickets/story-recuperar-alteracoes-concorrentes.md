---
tracker_id: ""
id: 2
type: story
title: "Recuperar alterações concorrentes"
parent: "epic-cadastro-formularios"
covers: ["E01-REQ-20", "E01-REQ-21", "E01-REQ-22", "E01-REQ-23", "E01-REQ-24", "E01-REQ-25", "E01-REQ-26", "E01-REQ-27", "E01-REQ-42", "E01-REQ-44", "E01-REQ-45", "E01-REQ-49", "E01-REQ-59", "E01-REQ-60"]
invariants: ["INV-1", "INV-3"]
context:
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/epic-cadastro-formularios.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html"
after: [1]
refined: true
hitl: false
risk: high
---

# Recuperar alterações concorrentes

## Description

Quando outra sessão salva o mesmo rascunho, a sessão desatualizada recupera a versão atual sem perder seu trabalho local. A pessoa compara a referência e reaplica manualmente as alterações desejadas.

## Requirements

- **E01-REQ-20 — Detecção de conflito:** IF outra sessão salvou o rascunho desde que o editor carregou sua versão, THEN o backend shall impedir a gravação desatualizada.
- **E01-REQ-21 — Aviso de conflito:** IF o backend recusar uma gravação por conflito, THEN o editor shall informar que o rascunho mudou.
- **E01-REQ-22 — Conteúdo local:** IF ocorrer um conflito, THEN o editor shall manter visível o conteúdo local não salvo para comparação.
- **E01-REQ-23 — Base atualizada:** IF ocorrer um conflito e a leitura atual for concluída, THEN o editor shall apresentar a versão salva mais recente como base editável.
- **E01-REQ-24 — Reaplicação manual:** WHEN a pessoa recupera um conflito, o editor shall permitir reaplicar manualmente as alterações escolhidas à versão salva.
- **E01-REQ-25 — Abas da mesma pessoa:** IF outra aba da mesma pessoa salvou o rascunho desde que o editor carregou sua versão, THEN o backend shall impedir a gravação desatualizada.
- **E01-REQ-26 — Conflito repetido:** IF o rascunho mudar novamente antes da gravação da recuperação, THEN o editor shall repetir a recuperação usando a versão salva mais recente.
- **E01-REQ-27 — Trabalho reaplicado:** IF ocorrer outro conflito durante a recuperação, THEN o editor shall manter o trabalho reaplicado visível para comparação.
- **E01-REQ-42 — Referência após salvar:** WHEN a pessoa salva uma recuperação, o editor shall manter visível a versão local original até a pessoa descartá-la ou sair.
- **E01-REQ-44 — Descarte de referência:** WHEN a pessoa solicita descartar a versão local original, o editor shall avisar antes do descarte.
- **E01-REQ-45 — Referência em novo conflito:** IF ocorrer outro conflito durante a recuperação, THEN o editor shall preservar a versão local original até a pessoa descartá-la ou sair.
- **E01-REQ-49 — Saída com referência local:** IF a pessoa tentar sair enquanto houver uma versão local original, THEN o editor shall avisar antes da saída.
- **E01-REQ-59 — Falha ao carregar versão atual:** IF a leitura da versão salva falhar durante a recuperação, THEN o editor shall manter o conteúdo local visível.
- **E01-REQ-60 — Nova tentativa de carregamento:** IF a leitura da versão salva falhar durante a recuperação, THEN o editor shall permitir uma nova tentativa.

## Invariants & Boundaries

- Binding invariants: `INV-1` — Formulários do gerente; `INV-3` — Acesso da administração.
- Must not change: o sistema nunca sobrescreve silenciosamente uma revisão mais recente nem descarta snapshots locais sem confirmação; este fluxo estende a confirmação de saída de alterações não salvas definida em E01-REQ-38/39.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-20, E01-REQ-25 | Duas sessões, inclusive duas abas da mesma pessoa, abrem a mesma revisão e tentam salvar | Uma gravação é confirmada; a desatualizada recebe conflito sem alterar os dados salvos nem publicar o rascunho | Teste concorrente no PostgreSQL e teste de integração React |
| E01-REQ-21–E01-REQ-24 | Após conflito, buscar versão atual e reaplicar manualmente uma alteração | Aviso aparece, conteúdo local continua visível, versão atual vira base editável e a pessoa pode reaplicar | Teste browser/API com duas sessões |
| E01-REQ-26, E01-REQ-27, E01-REQ-45 | Forçar um segundo salvamento durante a recuperação | O editor repete recuperação e mantém tanto a referência original quanto o trabalho reaplicado | Teste browser com conflitos repetidos |
| E01-REQ-42, E01-REQ-44, E01-REQ-49 | Salvar recuperação, descartar referência ou tentar sair com referência | Referência persiste até descarte/saída; descarte e saída são confirmados antes de ocorrer | Teste browser de estados e diálogos |
| E01-REQ-59, E01-REQ-60 | Falhar a leitura da versão atual e tentar novamente | Conteúdo local permanece visível e a ação de nova tentativa recupera a leitura quando a API volta | Teste browser com falha de rede controlada |

Verify: Em duas sessões do navegador, salve a mesma revisão em uma sessão e provoque conflito na outra; reaplique uma alteração, cause um segundo conflito e confirme que nenhum snapshot desaparece antes de descarte ou saída confirmados.

## References

- parent — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/epic-cadastro-formularios.md`, Requirements.
- architecture — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md`, AD-2 and AD-3.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md#state-patterns`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md#key-flows`.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html`.
