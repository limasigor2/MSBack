---
title: "PRD do épico — Cadastro de formulários"
template: prd-epic
label: "Epic PRD"
version: 1.2.0
status: final
created: "2026-12-30"
updated: "2026-12-30"
sources:
  - "../epic-cadastro-formularios.md"
  - "../../../initiative-formularios-por-equipe.md"
  - "../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md"
  - "../ux-epic-construcao-e-previa/ux-epic-construcao-e-previa.md"
  - "../ux-epic-construcao-e-previa/EXPERIENCE.md"
  - "../ux-epic-construcao-e-previa/DESIGN.md"
---

# PRD do épico — Cadastro de formulários

## Table of Contents

- [Contexto](#context)
- [Invariantes](#invariants)
- [Jornadas e fluxos](#journeys-and-flows)
- [Requisitos](#requirements)
- [Regras e falhas](#rules-edge-cases-and-failure-modes)
- [Medição](#instrumentation)
- [Integrações](#seams)
- [Especificidades do produto](#product-specifics)
- [Alterações no documento pai](#changes-to-the-parent)
- [Mapa preliminar de histórias](#chunky-story-slice-map)
- [Questões abertas](#open-questions)

## Context

O [épico de cadastro de formulários](../epic-cadastro-formularios.md) realiza a capacidade de construção e publicação (CAP-1) do [PRD da iniciativa](../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md). Na primeira entrega, gerentes e administração criam e pré-visualizam formulários por equipe.

O resultado mínimo de criação e prévia (OKR-1, faixa aceitável) é que todos os 3 a 5 participantes concluam, com ajuda permitida, um formulário de cinco seções com todos os tipos de pergunta.

Publicação, versionamento e cópia entre equipes pertencem ao épico, mas ficam para depois da primeira entrega. Download, respostas, consulta de respostas e aplicativo de campo pertencem a outros épicos.

As regras herdadas incluem o acesso por equipe do gerente (INV-1), acesso da administração (INV-3), publicação explícita (INV-8), preservação de versões (INV-10 a INV-12) e histórico separado na cópia (INV-14).

## Invariants

Aplicam-se as regras herdadas citadas em Contexto. A proteção contra conflito abaixo é uma decisão específica deste épico.

## Journeys and flows

**E01-UJ-1 — Criar e conferir:** uma gerente abre uma equipe que gerencia, entra em Formulários e cria um rascunho. O editor apresenta uma seção e uma pergunta opcional. Ela organiza cinco seções, configura os seis tipos de pergunta, salva e abre a prévia. A prévia não salva nem publica. A administração segue o mesmo fluxo com acesso a todas as equipes. (E01-REQ-01 a E01-REQ-19, E01-REQ-28, E01-REQ-37 a E01-REQ-41, E01-REQ-46 a E01-REQ-48, E01-REQ-50 a E01-REQ-57, E01-REQ-61 a E01-REQ-64)

**E01-UJ-2 — Recuperar um conflito:** duas pessoas, ou duas abas da mesma pessoa, abrem o mesmo rascunho. Uma salva; ao tentar salvar, a outra recebe um aviso e mantém seu conteúdo local. A versão salva abre como base editável; a pessoa compara com sua versão local e reaplica manualmente o que escolher. A referência local permanece após salvar, até a pessoa descartá-la ou sair. Se houver outro salvamento antes de concluir, o conflito é tratado novamente e tanto a referência original quanto o trabalho reaplicado são preservados. Se não for possível carregar a versão mais recente, a pessoa mantém o conteúdo local e pode tentar novamente. (E01-REQ-20 a E01-REQ-27, E01-REQ-42, E01-REQ-44, E01-REQ-45, E01-REQ-49, E01-REQ-59 e E01-REQ-60)

**E01-UJ-3 — Publicar e revisar, depois da primeira entrega:** uma pessoa autorizada publica explicitamente um formulário que atenda às regras de publicação. Ao alterá-lo mais tarde, trabalha em um novo rascunho enquanto a versão anterior continua disponível. (E01-REQ-29 a E01-REQ-33, E01-REQ-43)

**E01-UJ-4 — Copiar entre equipes, depois da primeira entrega:** uma pessoa autorizada copia um formulário para outra equipe; o original e seu histórico permanecem disponíveis à equipe anterior e a cópia usa histórico separado. (E01-REQ-34, E01-REQ-35 e E01-REQ-58)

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
- **E01-REQ-39 — Preservação na falha de saída:** Se o salvamento solicitado ao sair falhar, o editor deve manter a pessoa no editor.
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

### Medição

- **E01-REQ-36 (OKR-1) — Cenário mínimo:** A avaliação da primeira entrega deve registrar se cada um dos 3 a 5 gerentes e administradores participantes concluiu a criação e prévia de um formulário de cinco seções com todos os tipos de pergunta, com ajuda permitida.

## Rules, edge cases and failure modes

- **Edição simultânea:** várias pessoas podem editar o mesmo rascunho. Se uma pessoa tentar salvar depois que outra já salvou alterações, o sistema avisa sobre o conflito e impede esse salvamento.
- **Mesma pessoa em duas abas:** a proteção contra conflito também se aplica a abas distintas da mesma pessoa.
- **Recuperação de conflito:** abrir a versão salva como base editável e manter a versão local visível para comparação e reaplicação manual. Não há mesclagem automática.
- **Novo conflito na recuperação:** se outra pessoa salvar durante a comparação, o sistema mantém o trabalho reaplicado e a referência local original e repete a recuperação com a versão mais recente.
- **Proteção local:** manter as alterações locais enquanto o editor estiver aberto e avisar antes de sair ou descartar. A recuperação após fechamento inesperado ou recarga não é garantida.
- **Referência após salvar:** manter a versão local visível mesmo após salvar a recuperação, até a pessoa decidir descartá-la ou sair do editor.
- **Falha ao salvar:** o contrato de UX mantém os dados na tela e oferece nova tentativa.
- **Falha ao carregar a versão atual:** manter o conteúdo local na tela e permitir nova tentativa.
- **Saída com alterações pendentes:** o contrato de UX oferece salvar, descartar ou continuar editando.
- **Novo formulário sem título:** o salvamento é permitido; a lista o apresenta como “Sem título”.
- **Prévia incompleta:** a prévia abre com aviso; os critérios de publicação não bloqueiam a primeira entrega.

## Instrumentation

O cenário mínimo de criação e prévia é observado com 3 a 5 gerentes e administradores; todos precisam concluí-lo, com ajuda permitida (OKR-1; E01-REQ-36). A linha de base e as faixas superiores da iniciativa permanecem a definir no momento indicado no [ticket da iniciativa](../../../initiative-formularios-por-equipe.md).

## Seams

| Integração | Contrato e responsável |
| --- | --- |
| Gestão de equipes | Fornece o escopo de equipes e autorização; responsável: épico de gestão de equipes. |
| Aplicação React | Apresenta construção e prévia na primeira entrega; responsável: este épico. |
| Disponibilização e respostas | Consome versões publicadas posteriormente; responsável: próximo épico de disponibilização e recebimento. |

## Product specifics

O [contrato de experiência](../ux-epic-construcao-e-previa/EXPERIENCE.md) e a [direção visual](../ux-epic-construcao-e-previa/DESIGN.md) descrevem a primeira entrega. A escala visual de 4 px permanece uma hipótese de integração.

## Changes to the parent

Nenhuma. O usuário confirmou que as decisões detalham o épico sem mudar o PRD da iniciativa.

## Chunky story slice map

Mapa preliminar para discussão com Sofia, ainda sem criar ou refinar histórias:

| Recorte | Resultado |
| --- | --- |
| Construir e pré-visualizar | Percorrer a jornada de criação e prévia por equipe (E01-UJ-1). |
| Proteger alterações concorrentes | Recuperar um salvamento em conflito sem sobrescrita silenciosa (E01-UJ-2). |
| Publicar e revisar depois | Publicar uma versão e iniciar outra em rascunho (E01-UJ-3). |
| Copiar depois | Copiar entre equipes mantendo históricos separados (E01-UJ-4). |

| Cobertura preliminar | Recorte responsável |
| --- | --- |
| E01-REQ-01 a E01-REQ-19, E01-REQ-28, E01-REQ-37 a E01-REQ-41, E01-REQ-46 a E01-REQ-48, E01-REQ-50 a E01-REQ-57 e E01-REQ-61 a E01-REQ-64; INV-1 e INV-3 | Construir e pré-visualizar |
| E01-REQ-20 a E01-REQ-27, E01-REQ-42, E01-REQ-44, E01-REQ-45, E01-REQ-49, E01-REQ-59 e E01-REQ-60 | Proteger alterações concorrentes |
| E01-REQ-29 a E01-REQ-33 e E01-REQ-43; INV-8 e INV-10 a INV-12 | Publicar e revisar depois |
| E01-REQ-34, E01-REQ-35 e E01-REQ-58; INV-14 | Copiar depois |
| E01-REQ-36 (OKR-1) | Construir e pré-visualizar |

## Open questions

- **E01-OQ-1 — Detalhes de publicação e cópia:** Quais regras adicionais são necessárias para as entregas posteriores? Responsável: produto; necessárias antes do detalhamento dessas entregas.
- **E01-OQ-2 — Escala visual:** A escala de espaçamento de 4 px é compatível com o frontend? Responsável: design e frontend; necessária durante a integração visual.
