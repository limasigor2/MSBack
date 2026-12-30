---
tracker_id: ""
type: epic
title: "Disponibilização e recebimento"
parent: "initiative-formularios-por-equipe"
covers: ["CAP-2"]
okrs: ["OKR-1"]
invariants: ["INV-4", "INV-5", "INV-6", "INV-7", "INV-9", "INV-13", "INV-14"]
sources:
  - "_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md"
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
companions: []
after: ["epic-cadastro-formularios"]
refined: false
risk: high
---

# Disponibilização e recebimento

## Description

O backend disponibiliza versões publicadas somente aos técnicos autorizados e recebe respostas vinculadas ao formulário e à versão preenchida. Cada preenchimento tem UUID e data, e o reenvio do mesmo preenchimento não cria duplicata.

## Outcome

Técnicos autorizados baixam versões publicadas e enviam respostas válidas que permanecem associadas ao técnico e à versão preenchida.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Técnico consegue responder um formulário offline e sincronizar a resposta depois | Desconhecida | O backend recebe uma resposta válida e não duplica o mesmo preenchimento reenviado | A definir | A definir | Teste integrado de download e envio; metas numéricas serão definidas antes da avaliação | A detalhar |

## Invariants

- **INV-4 — Download do técnico:** O backend deve permitir que um técnico baixe somente formulários de equipes às quais pertence.
- **INV-5 — Identidade da resposta:** O backend deve associar cada resposta ao técnico que a enviou.
- **INV-6 — Versão respondida:** O backend deve preservar cada resposta associada à versão do formulário que o técnico baixou.
- **INV-7 — Alteração offline:** Se um formulário mudar após o download do técnico, o backend deve validar a resposta pela versão baixada e aceitar a resposta válida, sujeita às regras de acesso aplicáveis.
- **INV-9 — Respostas após remoção:** Se um técnico for removido de uma equipe, o backend deve negar o envio de respostas pendentes daquela equipe e o acesso aos recursos da equipe.
- **INV-13 — Conta desativada:** O backend deve bloquear o envio de respostas pendentes enquanto a conta do técnico estiver desativada.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, o backend deve associar as respostas da cópia a um histórico separado da nova equipe.

## Done when

- O backend disponibiliza para download somente versões publicadas de equipes às quais o técnico pertence.
- O backend recebe e armazena respostas com UUID, data e identidade do técnico; reenviar o mesmo preenchimento não cria duplicata.
- O backend rejeita respostas incompletas em perguntas obrigatórias e respostas incompatíveis com a versão preenchida.
- O backend nega o envio de respostas pendentes quando o técnico foi removido da equipe ou sua conta está desativada.
- As respostas da cópia de um formulário ficam em histórico separado do formulário original.

## Boundaries

- Non-goal: criar ou publicar formulários (E01), consultar respostas (E03) ou construir o aplicativo offline (E04).
- Open question: OQ-6 — Como tratar respostas pendentes quando a equipe fica inativa, em conjunto com a regra de acesso a equipes inativas?
- Touch point: API de equipes existente — valida associação e acesso do técnico; owner: `epic-gestao-de-times-via-api-rest`.
- Touch point: versões publicadas de formulários — consumidas de E01; owner: `epic-cadastro-formularios`.

## References

- initiative — `_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md`, Capabilities e Invariants.
- prd — `_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md`, E02: Disponibilização e recebimento.
