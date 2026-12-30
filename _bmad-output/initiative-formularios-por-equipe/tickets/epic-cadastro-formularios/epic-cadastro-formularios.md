---
tracker_id: ""
type: epic
title: "Cadastro de formulários"
parent: "initiative-formularios-por-equipe"
covers: ["CAP-1"]
okrs: ["OKR-1"]
invariants: ["INV-1", "INV-3", "INV-8", "INV-10", "INV-11", "INV-12", "INV-14"]
sources:
  - "_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md"
  - "_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/prd-epic-cadastro-formularios/prd-epic-cadastro-formularios.md"
companions:
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/ux-epic-construcao-e-previa.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/prd-epic-cadastro-formularios/prd-epic-cadastro-formularios.md"
  - "_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md"
after: []
risk: high
refined: true
---

# Cadastro de formulários

## Description

Gerentes e administração criam e pré-visualizam formulários associados às equipes que podem gerenciar. A publicação explícita e o versionamento disponibilizam versões aprovadas aos técnicos em etapa posterior.

## Outcome

Gerentes e administração criam e pré-visualizam formulários de suas equipes, e a primeira entrega é aceita quando todos os participantes concluem o cenário mínimo definido em OKR-1.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Cenário mínimo de criação e prévia de formulário | Desconhecida | Todos os 3 a 5 gerentes e administradores participantes concluem um formulário de cinco seções com todos os tipos de pergunta; ajuda é permitida | A definir | A definir | Observação do cenário de criação e prévia | 1 — Construir e pré-visualizar formulários |

## Invariants

- **INV-1 — Formulários do gerente:** O backend deve permitir que um gerente crie e consulte formulários somente das equipes que gerencia.
- **INV-3 — Acesso da administração:** O backend deve permitir que a administração acesse formulários e respostas de todas as equipes.
- **INV-8 — Publicação explícita:** O backend deve disponibilizar formulários para download pelos técnicos somente após publicação explícita.
- **INV-10 — Versões preservadas:** Quando um formulário publicado for alterado, o backend deve gerar uma nova versão e preservar a versão anterior para respostas offline.
- **INV-11 — Nova versão em rascunho:** Quando um formulário publicado for alterado, o backend deve iniciar a nova versão como rascunho.
- **INV-12 — Continuidade da versão publicada:** Enquanto uma nova versão estiver em rascunho, o backend deve manter disponível a versão publicada anterior.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, o backend deve manter o formulário original e seu histórico disponíveis para a equipe anterior e associar as respostas da cópia a um histórico separado da nova equipe.

## Requirements

### Primeira entrega: construção e prévia

- **E01-REQ-01 — Equipes do gerente:** O sistema deve permitir que um gerente crie e consulte formulários somente das equipes que gerencia.
- **E01-REQ-02 — Equipes da administração:** O sistema deve permitir que a administração acesse formulários de todas as equipes.
- **E01-REQ-03 — Entrada por equipe:** Quando a pessoa acessar o detalhe de uma equipe autorizada, o sistema deve oferecer acesso à lista de formulários dessa equipe.
- **E01-REQ-04 — Formulário novo:** Quando a pessoa criar um formulário, o editor deve iniciar o rascunho com uma seção e uma pergunta em branco não obrigatória.
- **E01-REQ-05 — Primeiro salvamento:** Quando a pessoa salvar um formulário novo pela primeira vez, o sistema deve incluí-lo na lista da equipe.
- **E01-REQ-06 — Rascunho sem título:** Se o rascunho salvo não tiver título, o sistema deve apresentá-lo na lista como “Sem título”.
- **E01-REQ-07 — Título:** O editor deve permitir alterar o título do formulário.
- **E01-REQ-08 — Descrição:** O editor deve permitir alterar a descrição do formulário.
- **E01-REQ-09 — Adicionar seção:** O editor deve permitir adicionar seções ao formulário.
- **E01-REQ-10 — Adicionar pergunta:** O editor deve permitir adicionar perguntas a uma seção.
- **E01-REQ-11 — Tipos de pergunta:** O editor deve oferecer múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre.
- **E01-REQ-12 — Obrigatoriedade:** O editor deve permitir definir cada pergunta como obrigatória ou opcional.
- **E01-REQ-13 — Alternativas:** O editor deve permitir configurar alternativas de perguntas de escolha.
- **E01-REQ-14 — Imagem no enunciado:** O editor deve permitir incluir imagem no enunciado da pergunta.
- **E01-REQ-15 — Escalas:** O editor deve permitir configurar os rótulos das escalas de estrelas e severidade de 1 a 5.
- **E01-REQ-16 — Severidade inicial:** Quando a pessoa criar uma pergunta de severidade, o editor deve apresentar os rótulos padrão leve, menor, média, maior e extrema para os valores de 1 a 5, respectivamente.
- **E01-REQ-17 — Salvamento explícito:** O editor deve salvar as alterações do rascunho somente após uma ação explícita da pessoa.
- **E01-REQ-18 — Prévia:** Quando a pessoa solicitar a prévia, o sistema deve apresentar título, descrição, seções e perguntas.
- **E01-REQ-19 — Rascunho incompleto:** Se o rascunho estiver incompleto, o sistema deve permitir sua prévia com um aviso.
- **E01-REQ-36 (OKR-1) — Cenário mínimo:** A avaliação da primeira entrega deve registrar se cada um dos 3 a 5 gerentes e administradores participantes concluiu a criação e prévia de um formulário de cinco seções com todos os tipos de pergunta, com ajuda permitida.
- **E01-REQ-20 — Detecção de conflito:** Se o rascunho tiver sido salvo por outra sessão desde a versão aberta, o sistema deve impedir o salvamento desatualizado.
- **E01-REQ-21 — Aviso de conflito:** Se o sistema impedir um salvamento por conflito, o editor deve informar que o rascunho mudou.
- **E01-REQ-22 — Conteúdo local:** Se ocorrer um conflito, o editor deve manter visível o conteúdo local não salvo para comparação.
- **E01-REQ-23 — Base atualizada:** Se ocorrer um conflito, o editor deve apresentar a versão salva mais recente como base editável.
- **E01-REQ-24 — Reaplicação manual:** Durante a recuperação de conflito, o editor deve permitir reaplicar manualmente alterações à versão salva.
- **E01-REQ-25 — Abas da mesma pessoa:** Se outra aba da mesma pessoa tiver salvo o rascunho desde a versão aberta, o sistema deve aplicar a proteção de conflito.
- **E01-REQ-26 — Conflito repetido:** Se o rascunho mudar novamente antes do salvamento da recuperação, o sistema deve repetir a recuperação com a versão salva mais recente.
- **E01-REQ-27 — Trabalho reaplicado:** Se ocorrer novo conflito durante a recuperação, o editor deve manter o trabalho reaplicado para comparação.
- **E01-REQ-28 — Falha de salvamento:** Se o salvamento falhar, o editor deve manter os dados na tela.
- **E01-REQ-37 — Salvar sem título:** Se o rascunho não tiver título, o sistema deve permitir seu salvamento.
- **E01-REQ-38 — Saída com alterações:** Se a pessoa tentar sair com alterações não salvas, o editor deve oferecer salvar, descartar ou continuar editando.
- **E01-REQ-39 — Preservação na falha de saída:** Se o salvamento solicitado ao sair falhar, o sistema deve manter a pessoa no editor.
- **E01-REQ-40 — Erro de carregamento:** Se o carregamento de equipes, formulários ou rascunho falhar, o sistema deve informar a falha em vez de apresentar uma lista vazia.
- **E01-REQ-41 — Ordenação acessível:** O editor deve oferecer controles de ordenação de seções e perguntas utilizáveis por teclado.
- **E01-REQ-42 — Referência após salvar:** Após salvar uma recuperação, o editor deve manter visível a versão local de referência até a pessoa descartá-la ou sair do editor.
- **E01-REQ-44 — Descarte de referência:** Quando a pessoa solicitar o descarte da versão local de referência, o editor deve avisar antes do descarte.
- **E01-REQ-45 — Referência em novo conflito:** Se ocorrer novo conflito durante a recuperação, o editor deve preservar a referência local original até a pessoa descartá-la ou sair.
- **E01-REQ-46 — Resposta de imagem:** O editor deve permitir configurar uma pergunta cuja resposta contém uma imagem.
- **E01-REQ-47 — Prévia de múltipla escolha:** A prévia deve permitir selecionar qualquer quantidade de alternativas de uma pergunta de múltipla escolha.
- **E01-REQ-48 — Antes do primeiro salvamento:** Enquanto um formulário novo não tiver sido salvo, o sistema não deve incluí-lo na lista da equipe.
- **E01-REQ-49 — Saída com referência local:** Se a pessoa tentar sair enquanto houver uma referência local de recuperação, o editor deve avisar antes da saída.
- **E01-REQ-50 — Remover seção:** O editor deve permitir remover seções do formulário.
- **E01-REQ-51 — Ordenar seções:** O editor deve permitir ordenar seções do formulário.
- **E01-REQ-52 — Remover pergunta:** O editor deve permitir remover perguntas de uma seção.
- **E01-REQ-53 — Ordenar perguntas:** O editor deve permitir ordenar perguntas em uma seção.
- **E01-REQ-54 — Ordenar alternativas:** O editor deve permitir ordenar alternativas de perguntas de escolha.
- **E01-REQ-55 — Prévia sem salvar:** Quando a pessoa abrir a prévia, o sistema não deve salvar o rascunho.
- **E01-REQ-56 — Prévia sem publicar:** Quando a pessoa abrir a prévia, o sistema não deve publicar o formulário.
- **E01-REQ-57 — Nova tentativa de salvamento:** Se o salvamento falhar, o editor deve permitir uma nova tentativa.
- **E01-REQ-59 — Falha ao carregar versão atual:** Se o carregamento da versão salva falhar durante a recuperação de conflito, o editor deve manter o conteúdo local na tela.
- **E01-REQ-60 — Nova tentativa de carregamento:** Se o carregamento da versão salva falhar durante a recuperação de conflito, o editor deve permitir uma nova tentativa.
- **E01-REQ-61 — Salvar rascunho incompleto:** O sistema deve permitir salvar um rascunho incompleto.
- **E01-REQ-62 — Indicação de alterações:** Se houver alterações não salvas, o editor deve indicar que existem alterações pendentes.
- **E01-REQ-63 — Acesso negado:** Se o acesso à equipe for negado, o sistema deve informar que a equipe não está disponível para a sessão.
- **E01-REQ-64 — Persistência do rascunho:** Quando um salvamento for concluído, o sistema deve manter as alterações do rascunho para consulta posterior.

### Entregas posteriores do mesmo épico

- **E01-REQ-29 — Publicação explícita:** Quando a pessoa autorizada solicitar a publicação, o sistema deve publicar o formulário somente se as regras de publicação forem atendidas.
- **E01-REQ-30 — Conteúdo para publicar:** Se o formulário não tiver ao menos uma seção e uma pergunta, o sistema deve recusar a publicação.
- **E01-REQ-31 — Alternativas para publicar:** Se uma pergunta de escolha tiver menos de duas alternativas, o sistema deve recusar a publicação.
- **E01-REQ-32 — Revisão publicada:** Quando um formulário publicado for alterado, o sistema deve iniciar uma nova versão como rascunho.
- **E01-REQ-33 — Versão anterior:** Enquanto a nova versão estiver em rascunho, o sistema deve manter disponível a versão publicada anterior.
- **E01-REQ-34 — Original da cópia:** Quando um formulário for copiado para outra equipe, o sistema deve manter o formulário original disponível para a equipe anterior.
- **E01-REQ-35 — Histórico da cópia:** Quando um formulário for copiado para outra equipe, o sistema deve associar as respostas da cópia a um histórico separado da nova equipe.
- **E01-REQ-43 — Preservação da versão:** Quando um formulário publicado for alterado, o sistema deve preservar a versão anterior para respostas offline.
- **E01-REQ-58 — Histórico original:** Quando um formulário for copiado para outra equipe, o sistema deve manter o histórico original disponível para a equipe anterior.
## Done when

- Todos os 3 a 5 participantes concluem, com ajuda permitida, a criação e prévia de um formulário de cinco seções com todos os tipos de pergunta.
- A verificação demonstra que uma gravação desatualizada é recusada sem descartar o conteúdo local e que a recuperação pode ser repetida após outro conflito.
- O backend recusa gravações sem pré-condição e protege a gravação condicional contra concorrência; uma resposta perdida no primeiro salvamento não cria formulário duplicado.
- Em equipe inativa, gerente/admin autorizados podem listar e ler formulários, mas não criar ou salvar; tentativa de gravação retorna `team_inactive` e preserva o trabalho local.
- O formulário possui título e descrição; criadores organizam seções e perguntas e definem perguntas obrigatórias e alternativas.
- O editor oferece múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre; imagens JPEG e PNG aceitam até 1 MiB (1.048.576 bytes) cada; escalas de estrelas e severidade vão de 1 a 5, com rótulos configuráveis e padrões de severidade 1 leve, 2 menor, 3 média, 4 maior e 5 extrema.
- A publicação recusa formulários sem ao menos uma seção e uma pergunta, ou perguntas de escolha com menos de duas alternativas.
- Alterar formulário publicado gera nova versão em rascunho e preserva a versão publicada anterior até a publicação explícita da nova versão.
- Ao copiar um formulário, a equipe anterior continua usando o original e consultando seu histórico, enquanto a nova equipe usa um histórico de respostas separado.

## Boundaries

- Non-goal: construir o aplicativo de campo, disponibilizar formulários para download, receber respostas ou consultar respostas na primeira entrega.
- Touch point: API de equipes existente — autorização de gerente e escopo por equipe; owner: `epic-gestao-de-times-via-api-rest`.
- Touch point: aplicação React existente — recebe a construção e prévia de formulários; owner: this epic.

## References

- initiative — `_bmad-output/initiative-formularios-por-equipe/initiative-formularios-por-equipe.md`, Capabilities e Invariants.
- prd — `_bmad-output/initiative-formularios-por-equipe/prd-formularios-por-equipe/prd-formularios-por-equipe.md`, E01: Cadastro de formulários.
- prd-epic — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/prd-epic-cadastro-formularios/prd-epic-cadastro-formularios.md`, Requirements, Chunky story slice map.
- arch-epic — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/arch-epic-cadastro-formularios/arch-epic-cadastro-formularios.md`, AD-1–AD-5, Story seam contracts.
- ux-epic — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/ux-epic-construcao-e-previa.md`, fluxo e estados da primeira entrega.
- experience — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/EXPERIENCE.md`, jornadas, acessibilidade e limites da primeira entrega.
- design — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/DESIGN.md`, direção visual do editor.
- wireframe — `_bmad-output/initiative-formularios-por-equipe/tickets/epic-cadastro-formularios/ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html`, telas e estados demonstráveis.

## Notes

- Assumption: A escala de espaçamento de 4 px do DESIGN.md é hipótese a confirmar na integração com o frontend.
- Decision: Em 2026-12-30, o usuário confirmou adotar na ordem do PRD os quatro recortes propostos para E01: construir/pré-visualizar, proteger alterações concorrentes, publicar/revisar e copiar.
- Decision: Em 2026-12-30, o usuário confirmou a arquitetura existente como concluída e autorizou adotá-la, embora o frontmatter do arquivo ainda indique `status: draft`; o documento original permanece sem edição.
- Decision: Em 2026-12-30, imagens no enunciado e na resposta aceitam JPEG e PNG; formatos adicionais estão fora do requisito atual.
- Decision: A decisão do usuário sobre JPEG e PNG supersede a pergunta de formatos ainda aberta no documento de arquitetura.
- Decision: Em 2026-12-30, o limite máximo por imagem é 1 MiB (1.048.576 bytes), substituindo a hipótese decimal do documento de arquitetura.
- Decision: E01-REQ-20 a E01-REQ-27, E01-REQ-42, E01-REQ-44, E01-REQ-45, E01-REQ-49, E01-REQ-59 e E01-REQ-60 definem a recuperação manual de conflitos e resolvem a pergunta anterior sobre edição simultânea.
- Decision: O contrato arquitetural AD-1 para equipes inativas foi adotado: pessoas autorizadas podem consultar, mas não criar nem salvar formulários.
- Open question: A experiência de publicação/revisão e cópia precisa ser definida antes do detalhamento das entregas posteriores; o contrato UX atual cobre somente a primeira entrega.
- Open question: Operações deve definir orçamento de carga, latência e retenção para documentos com imagens antes da liberação em produção.
