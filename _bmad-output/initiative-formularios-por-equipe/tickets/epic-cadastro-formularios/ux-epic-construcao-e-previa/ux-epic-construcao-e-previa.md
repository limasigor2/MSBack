---
title: "UX — Cadastro e prévia de formulários"
template: ux-epic
label: "Epic UX Design"
version: 1.1.0
status: final
created: "2026-12-30"
updated: "2026-12-30"
sources:
  - "../epic-cadastro-formularios.md"
  - "../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md"
  - "https://www.msservico.com.br/"
  - "http://www.msservico.com.br/css/geral.css"
  - "../../../../../front/src/TeamDashboard.tsx"
  - "../../../../../front/src/TeamDashboard.css"
  - "../../../../../front/src/TeamDetail.tsx"
  - "../../../../../front/src/PeopleAdmin.tsx"
  - "../../../../../front/src/PeopleAdmin.css"
companions:
  - EXPERIENCE.md
  - DESIGN.md
---

# UX — Cadastro e prévia de formulários

## Table of Contents

- [Context and inherited system](#context-and-inherited-system)
- [Screens and IA](#screens-and-ia)
- [Flows and journeys](#flows-and-journeys)
- [States and edge cases](#states-and-edge-cases)
- [Component and visual deltas](#component-and-visual-deltas)
- [Microcopy and accessibility](#microcopy-and-accessibility)
- [Mockups and visual references](#mockups-and-visual-references)
- [System impact and deferred](#system-impact-and-deferred)
- [Open questions](#open-questions)

## Context and inherited system

O escopo é o primeiro recorte do épico E01: gerentes e administração criam e pré-visualizam formulários por equipe. Publicação, download, respostas, consulta de respostas e aplicativo offline estão fora desta entrega. O cenário de aceitação envolve 3 a 5 participantes criando e pré-visualizando um formulário com cinco seções e todos os tipos de pergunta; ajuda é permitida. Ver [o ticket de Cadastro de formulários](../epic-cadastro-formularios.md) e o [PRD da iniciativa](../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md).

Não há `DESIGN.md` ou `EXPERIENCE.md` de sistema para herdar. O front existente usa uma área administrativa React com cabeçalho, navegação lateral que se adapta a telas menores e superfícies em cartões; esses padrões são referência de integração, não uma exigência de cópia. O usuário escolheu começar por wireframes, com uma estrutura familiar ao Google Forms e as cores do [site da MS Serviços](https://www.msservico.com.br/).

Em caso de conflito, o PRD aprovado e o ticket do épico prevalecem sobre este contrato visual; este documento traduz os requisitos para a interface sem ampliar o escopo.

## Screens and IA

O fluxo contém seleção de equipe, detalhe da equipe com acesso a formulários, lista de formulários, editor de rascunho e prévia. O usuário decidiu que o acesso aos formulários fica dentro do detalhe da equipe, não em uma opção global na navegação. A primeira tela e o editor ficam descritos em [Information Architecture](EXPERIENCE.md#information-architecture); o editor usa índice lateral e edição inline por cartão.

O editor inclui título, descrição, seções ordenáveis e perguntas ordenáveis. O usuário escolheu que cada pergunta se expande no próprio cartão para editar tipo, enunciado e configurações. O salvamento é explícito; a interface mostra alterações não salvas e confirma antes de sair, oferecendo salvar, descartar ou continuar.

## Flows and journeys

O fluxo de criação e prévia parte do escopo de equipe e termina na conferência do formulário, sem publicação. A sequência e a recuperação de falha estão em [Key Flows](EXPERIENCE.md#key-flows); contempla cinco seções, todos os tipos de pergunta, perguntas obrigatórias e ordenação, como exige o critério de aceitação de CAP-1 e OKR-1.

## States and edge cases

O contrato define carregamento e falha ao carregar no detalhe da equipe, listas vazias, edição sem perguntas, salvamento manual, falha de salvamento, perda de conexão, rascunho incompleto, dados desatualizados, foco por teclado e acesso negado. A prévia abre com avisos para conteúdo incompleto; regras de publicação não bloqueiam esta primeira entrega. Não há promessa de fila offline no editor administrativo. A matriz completa está em [State Patterns](EXPERIENCE.md#state-patterns).

## Component and visual deltas

A direção confirmada é priorizar a clareza e a familiaridade de um construtor de formulários, com a identidade azul e amarela da MS Serviços. O CSS do site define amarelo `#F0CE3D`, azul `#1D8DC1`–`#1F6F90`, fundo `#F8F8F8` e texto `#3D4956`; o `DESIGN.md` registra os tokens e seu uso no editor. A semelhança com Google Forms é uma referência de interação, não uma cópia de marca.

## Microcopy and accessibility

Os rótulos e mensagens são curtos, em português, e distinguem salvar, pré-visualizar e publicar. Campos têm rótulos persistentes; seções e perguntas podem ser reordenadas por controles acessíveis a teclado; o diálogo de saída nomeia salvar, descartar e continuar. Ver [Voice and Tone](EXPERIENCE.md#voice-and-tone) e [Accessibility Floor](EXPERIENCE.md#accessibility-floor).

## Mockups and visual references

O usuário pediu wireframes antes de telas estilizadas. [Wireframe interativo do cadastro](wireframes/form-editor-wireframe.html) cobre equipe, o cartão de acesso a formulários no detalhe, lista, editor, prévia e estados demonstráveis. A comparação inicial de três estruturas permanece em `.working/` como referência descartável.

## System impact and deferred

Não há UX system pai para alterar. O `DESIGN.md` local define os tokens para este épico. [A matriz de requisitos](EXPERIENCE.md#requirement-coverage-and-deferrals) marca o que esta interface cobre e o que permanece sem superfície visual nesta entrega: publicação, validação para publicação, versionamento, cópia entre equipes, download, respostas, consulta, app de campo offline e comunicação ao cliente.

## Open questions

- **Edição simultânea:** definir comportamento quando outra pessoa altera o mesmo rascunho; produto/backend antes de implementar concorrência.
- **Escala de espaçamento:** a escala de 4 px no `DESIGN.md` ainda é hipótese; confirmar ao integrar com o sistema visual do frontend.
