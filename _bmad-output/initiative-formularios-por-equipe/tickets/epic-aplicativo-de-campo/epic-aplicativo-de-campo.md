---
tracker_id: ""
type: epic
title: "Aplicativo de campo"
parent: "initiative-formularios-por-equipe"
covers: ["CAP-4"]
okrs: ["OKR-1"]
invariants: ["INV-4", "INV-6", "INV-7", "INV-9", "INV-13", "INV-14"]
sources:
  - "_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md"
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
companions: []
after: ["epic-disponibilizacao-e-recebimento"]
refined: false
risk: high
---

# Aplicativo de campo

## Description

Técnicos baixam formulários, preenchem sem conexão e sincronizam respostas quando a conexão retorna ou sob solicitação. O aplicativo mantém preenchimentos pendentes e recusados disponíveis para conclusão e reenvio, respeitando as regras de acesso.

## Outcome

Técnicos conseguem responder formulários em campo sem conexão e sincronizar as respostas depois, com o fluxo de ponta a ponta demonstrado conforme OKR-1.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Técnico consegue responder um formulário offline e sincronizar a resposta depois | Desconhecida | Demonstração de preenchimento sem conexão e sincronização posterior | A definir | A definir | Teste integrado do fluxo offline; linha de base e metas numéricas serão definidas antes da avaliação | A detalhar |

## Invariants

- **INV-4 — Download do técnico:** O backend deve permitir que um técnico baixe somente formulários de equipes às quais pertence.
- **INV-6 — Versão respondida:** O backend deve preservar cada resposta associada à versão do formulário que o técnico baixou.
- **INV-7 — Alteração offline:** Se um formulário mudar após o download do técnico, o backend deve validar a resposta pela versão baixada e aceitar a resposta válida, sujeita às regras de acesso aplicáveis.
- **INV-9 — Respostas após remoção:** Se um técnico for removido de uma equipe, o backend deve negar o envio de respostas pendentes daquela equipe e o acesso aos recursos da equipe.
- **INV-13 — Conta desativada:** O backend deve bloquear o envio de respostas pendentes enquanto a conta do técnico estiver desativada.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, as respostas da cópia devem usar histórico separado do formulário original.

## Done when

- O técnico baixa formulários autorizados e consegue preencher um formulário sem conexão.
- O aplicativo mantém pelo menos dois rascunhos simultâneos e preserva no aparelho preenchimentos recusados para correção e reenvio.
- O aplicativo atualiza formulários e envia respostas pendentes automaticamente quando há conexão e também sob solicitação do técnico.
- Após envio bem-sucedido, o aplicativo permite iniciar um novo preenchimento.
- O fluxo demonstra uma resposta offline sincronizada depois da reconexão, respeitando a versão baixada e as regras de acesso.
- A avaliação registra a linha de base e as metas numéricas bom e excelente de OKR-1.

## Boundaries

- Non-goal: criar formulários (E01), disponibilizar versões e receber respostas (E02), consultar respostas (E03) ou implementar comunicação ao cliente (E05).
- Open question: OQ-7 — Qual linha de base e quais metas numéricas bom e excelente complementam a medida de preencher offline e sincronizar depois?
- Touch point: API de download e recebimento — consumida de E02; owner: `epic-disponibilizacao-e-recebimento`.
- Touch point: publicação e versões de formulário — consumidas de E01; owner: `epic-cadastro-formularios`.

## References

- initiative — `_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md`, Capabilities e Invariants.
- prd — `_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md`, E04: Aplicativo de campo.
