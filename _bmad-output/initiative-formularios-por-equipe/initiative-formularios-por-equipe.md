---
tracker_id: ""
type: initiative
title: "Formulários por equipe com preenchimento offline"
parent: ""
covers: []
okrs: ["OKR-1"]
sources:
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
  - "_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md"
companions:
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
after: []
risk: high
---

# Formulários por equipe com preenchimento offline

## Description

Esta iniciativa permite que equipes criem formulários e que técnicos os preencham em campo sem conexão, preservando respostas para análise posterior. Após a remoção de um técnico da equipe, o envio de respostas pendentes daquela equipe não é permitido.

## Outcome

Técnicos poderão responder formulários sem conexão e sincronizar as respostas depois; gerentes e administração poderão criar formulários e consultar respostas conforme o escopo de equipe. A linha de base e as metas numéricas bom e excelente permanecem a definir em OKR-1.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Children |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Técnico consegue responder um formulário offline e sincronizar a resposta depois | Desconhecida | Na primeira entrega, todos os 3 a 5 gerentes e administradores participantes concluem o cenário de criação e prévia de um formulário com cinco seções e todos os tipos de pergunta; ajuda é permitida. Para o fluxo offline, demonstração de preenchimento e sincronização posterior | A definir | A definir | Observação do cenário mínimo da primeira entrega e demonstração do fluxo offline completo; linha de base e metas numéricas bom/excelente ainda serão definidas | E01–E04 (E05 estacionado) |

## Capabilities

| ID | Capability / Workstream | Owning Children | OKRs Moved |
| --- | --- | --- | --- |
| CAP-1 / E01 | Criar, visualizar e publicar formulários por equipe | E01 (confirmado; publicação posterior à primeira entrega) | OKR-1 |
| CAP-2 / E02 | Disponibilizar versões para download e receber respostas | E02 (confirmado; posterior à primeira entrega) | OKR-1 |
| CAP-3 / E03 | Permitir análise das respostas por gerentes e administração | E03 (confirmado; posterior à primeira entrega) | OKR-1 |
| CAP-4 / E04 | Preencher formulários offline em aplicativo de campo posterior | E04 (confirmado; posterior) | OKR-1 |
| CAP-5 / E05 | Apoiar comunicação posterior de informações ao cliente | E05 (estacionado; não necessário agora) | OKR-1 |

## Invariants

- **INV-1 — Formulários do gerente:** O backend deve permitir que um gerente crie e consulte formulários somente das equipes que gerencia.
- **INV-2 — Respostas do gerente:** O backend deve permitir que um gerente consulte respostas somente das equipes que gerencia.
- **INV-3 — Acesso da administração:** O backend deve permitir que a administração acesse formulários e respostas de todas as equipes.
- **INV-4 — Download do técnico:** O backend deve permitir que um técnico baixe somente formulários de equipes às quais pertence.
- **INV-5 — Identidade da resposta:** O backend deve associar cada resposta ao técnico que a enviou.
- **INV-6 — Versão respondida:** O backend deve preservar cada resposta associada à versão do formulário que o técnico baixou.
- **INV-7 — Alteração offline:** Se um formulário mudar após o download do técnico, o backend deve validar a resposta pela versão baixada e aceitar a resposta válida, sujeita às regras de acesso aplicáveis.
- **INV-8 — Publicação explícita:** O backend deve disponibilizar formulários para download pelos técnicos somente após publicação explícita.
- **INV-9 — Respostas após remoção:** Se um técnico for removido de uma equipe, o backend deve negar o envio de respostas pendentes daquela equipe e o acesso aos recursos da equipe.
- **INV-10 — Versões preservadas:** Quando um formulário publicado for alterado, o backend deve gerar uma nova versão e preservar a versão anterior para respostas offline.
- **INV-11 — Nova versão em rascunho:** Quando um formulário publicado for alterado, o backend deve iniciar a nova versão como rascunho.
- **INV-12 — Continuidade da versão publicada:** Enquanto uma nova versão estiver em rascunho, o backend deve manter disponível a versão publicada anterior.
- **INV-13 — Conta desativada:** O backend deve bloquear o envio de respostas pendentes enquanto a conta do técnico estiver desativada.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, o backend deve manter o formulário original e seu histórico disponíveis para a equipe anterior e associar as respostas da cópia a um histórico separado da nova equipe.

## Done when

- Na primeira entrega, 3 a 5 gerentes e administradores concluem, com ajuda permitida, a criação e prévia de um formulário de cinco seções com todos os tipos de pergunta (CAP-1, OKR-1).
- A publicação recusa formulários sem ao menos uma seção e uma pergunta, ou perguntas de escolha com menos de duas alternativas; formulários publicados ficam disponíveis para técnicos autorizados e uma versão publicada continua disponível enquanto sua nova versão está em rascunho (CAP-1, INV-4, INV-8, INV-10–INV-12).
- O backend recebe e armazena respostas com UUID e data, incluindo imagens; o reenvio do mesmo preenchimento não cria duplicata, e a verificação demonstra rejeição de resposta obrigatória ausente ou incompatível com a versão preenchida (CAP-2, INV-5–INV-7, INV-13).
- Gerentes consultam respostas somente de equipes que gerenciam e a administração consulta respostas de todas as equipes; a visualização demonstra data, perguntas, respostas e imagens (CAP-3, INV-1–INV-3).
- O aplicativo de campo demonstra preenchimento sem conexão, manutenção de pelo menos dois rascunhos, preservação local de preenchimentos recusados para correção e envio, e sincronização automática com conexão e sob solicitação do técnico (CAP-4).
- A verificação demonstra que um técnico consegue responder um formulário offline e sincronizar a resposta depois; o reenvio pendente após remoção da equipe é negado (INV-9, OKR-1).
- Ao copiar um formulário para outra equipe, a equipe anterior continua respondendo ao formulário original e consultando seu histórico, enquanto as respostas da cópia ficam em histórico separado (INV-14).
- Antes da avaliação da iniciativa, a gestão registra a linha de base e as metas numéricas bom e excelente de OKR-1; CAP-5/E05 permanece estacionado e não é critério de aceitação atual.

## Boundaries

- Non-goal: entregar o aplicativo de campo offline nesta primeira entrega; CAP-4/E04 é posterior.
- Non-goal: associar respostas a clientes ou atendimentos nesta entrega.
- Non-goal: enviar e-mails ou implementar resposta automática nesta entrega; CAP-5/E05 é posterior.
- Non-goal: retirar de circulação um formulário publicado nesta entrega.
- Touch point: API de equipes existente — formulários e respostas usam equipes para escopo de autorização; owner: epic-gestao-de-times-via-api-rest.
- Touch point: aplicação React existente — recebe construção e prévia na primeira entrega e consulta de respostas depois; owners: E01 e E03.

## References

- prd — `_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md`, Matriz de capacidades, Mapa de épicos, Invariantes e Decisões pendentes.
- epic — `_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md`, INV-5 e REQ-26, negação de acesso a recursos após remoção de equipe, adotada em INV-9.

## Notes

- Decision: Em 2026-12-30, o usuário confirmou o PRD aprovado como fonte; o frontmatter da fonte foi atualizado para `status: approved`.
- Decision: Para esta derivação, a divisão E01–E05 é confirmada e o PRD aprovado define a primeira entrega como construção e prévia; publicação, disponibilização para download, recebimento e consulta ficam para entregas posteriores.
- Decision: Em 2026-12-30, o usuário pediu executar o fatiamento pelo mapa do PRD, começando por E01; E05 fica estacionado e OQ-6/OQ-7 permanecem abertas para os épicos e a avaliação correspondentes.
- Decision: Em 2026-12-30, o fatiamento adota a ordem e as dependências do mapa confirmado: E01, E02 após E01, E03 após E02 e E04 após E02; E05 fica estacionado.
- Decision: OQ-1 está resolvida pelo PRD: o backend bloqueia respostas pendentes quando a conta do técnico está desativada.
- Decision: OQ-3 está resolvida pelo PRD: download/atualização de formulários e envio pendente são automáticos com conexão e também disponíveis sob solicitação do técnico.
- Decision: Em 2026-12-30, o usuário decidiu não permitir o envio de respostas pendentes após remoção da equipe; esta decisão alinha INV-9 ao épico de equipes e prevalece nesta derivação sobre a exceção descrita no PRD.
- Decision: Em 2026-12-30, o usuário definiu os rótulos padrão de severidade: 1 leve, 2 menor, 3 média, 4 maior e 5 extrema; o criador pode configurar os rótulos.
- Decision: Em 2026-12-30, ao copiar formulário para outra equipe, o original e seu histórico permanecem disponíveis à equipe anterior e a cópia usa histórico separado para a nova equipe.
- Decision: Em 2026-12-30, a medida qualitativa de OKR-1 é conseguir responder um formulário offline e sincronizar depois; linha de base e metas numéricas bom/excelente continuam sem definição.
- Parked: CAP-5 — E05, Gmail, resposta automática e conteúdo de comunicação ao cliente não são necessários agora; ficam fora da entrega atual e só serão retomados se priorizados.
- Decision: A menção em Boundaries a uma exceção de envio pendente aguardando conciliação é histórica; a decisão de 2026-12-30 não permite envio após remoção da equipe.
- Decision: O PRD foi alinhado em 2026-12-30 à decisão do usuário sobre remoção, cópia, rótulos, medição e E05 estacionado.
- Open question: OQ-6 — Quais regras se aplicam a respostas e histórico quando uma equipe fica inativa e a outras mudanças de contexto não cobertas pela decisão de cópia? Resolver em E02/E03 antes de detalhar os casos afetados.
- Open question: OQ-7 — Qual linha de base e quais metas numéricas de sucesso bom e excelente complementam a medida qualitativa de preenchimento offline e sincronização posterior? Resolver em E04 antes da avaliação do resultado.
