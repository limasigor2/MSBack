---
tracker_id: ""
type: epic
title: "Consulta de respostas"
parent: "initiative-formularios-por-equipe"
covers: ["CAP-3"]
okrs: ["OKR-1"]
invariants: ["INV-1", "INV-2", "INV-3", "INV-14"]
sources:
  - "_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md"
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
companions: []
after: ["epic-disponibilizacao-e-recebimento"]
refined: false
risk: high
---

# Consulta de respostas

## Description

Gerentes consultam respostas das equipes que gerenciam e a administração consulta respostas de todas as equipes. A visualização mostra data do preenchimento, perguntas, respostas e imagens.

## Outcome

Gerentes e administração analisam respostas usando somente os dados das equipes que podem consultar.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Técnico consegue responder um formulário offline e sincronizar a resposta depois, com análise posterior | Desconhecida | Gerentes autorizados e administração consultam respostas armazenadas de acordo com seu escopo | A definir | A definir | Teste integrado de consulta por papel e equipe | A detalhar |

## Invariants

- **INV-1 — Formulários do gerente:** O backend deve permitir que um gerente consulte formulários somente das equipes que gerencia.
- **INV-2 — Respostas do gerente:** O backend deve permitir que um gerente consulte respostas somente das equipes que gerencia.
- **INV-3 — Acesso da administração:** O backend deve permitir que a administração acesse formulários e respostas de todas as equipes.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, o backend deve preservar o histórico original para a equipe anterior e manter separado o histórico da cópia.

## Done when

- Um gerente consulta respostas somente das equipes que gerencia e a administração consulta respostas de todas as equipes.
- A visualização mostra data do preenchimento, perguntas, respostas e imagens.
- A consulta do formulário original preserva seu histórico depois da cópia, e a cópia apresenta somente seu histórico separado.
- O acesso a respostas e histórico de equipe inativa segue a decisão registrada para OQ-6.

## Boundaries

- Non-goal: criar formulários (E01), receber respostas (E02), construir o aplicativo de campo (E04) ou implementar comunicação ao cliente (E05).
- Open question: OQ-6 — Como permitir consulta de respostas e histórico quando uma equipe fica inativa, sem contrariar as regras de acesso existentes?
- Touch point: aplicação React existente — adiciona consulta de respostas ao sistema; owner: this epic.
- Touch point: respostas armazenadas por E02 — consumidas para análise; owner: `epic-disponibilizacao-e-recebimento`.

## References

- initiative — `_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md`, Capabilities e Invariants.
- prd — `_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md`, E03: Consulta de respostas.
