---
name: "MS Form — Cadastro de formulários"
status: final
sources:
  - ../epic-cadastro-formularios.md
  - ../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md
  - ../../../../../front/src/TeamDashboard.tsx
  - ../../../../../front/src/TeamDetail.tsx
  - ../../../../../front/src/TeamDashboard.css
  - https://www.msservico.com.br/
  - http://www.msservico.com.br/css/geral.css
updated: "2026-12-30"
---

# MS Form — Experience do cadastro de formulários

## Foundation

Web administrativa existente em React. Esta entrega cobre o cadastro e a prévia de formulários por equipe no épico E01. Não cobre publicação, download, respostas, consulta nem o aplicativo de campo. Não existe um sistema UX pai; o `DESIGN.md` desta entrega registra a paleta da MS Serviços e as escolhas visuais locais. O usuário prefere começar com wireframes e quer uma estrutura familiar ao Google Forms. O usuário escolheu iniciar pelo detalhe da equipe, usar seletor de seção no mobile, começar novos rascunhos com uma seção e uma pergunta opcional e salvar manualmente. Nomes de equipes e formulários nos wireframes são exemplos, não dados reais.

## Requirement Coverage and Deferrals

| Source requirement | Surface or owner | Treatment |
|---|---|---|
| OKR-1 and CAP-1: create and preview a five-section form with every question type | Team selection → team detail → form list → editor → preview | Covered in this first delivery; the acceptance flow is in [Key Flows](#key-flows). |
| CAP-1: title, description, sections, questions, ordering, required/optional, choices, image prompt/answer, six types, configurable 1–5 scales | Editor and preview | Covered by the editor cards and preview; severity defaults to Leve, Menor, Média, Maior, Extrema. |
| INV-1 and INV-3: manager and administrator team scope | Team selection and form list; authorization stays with the [existing team-management epic](../../../../epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md) | Show only teams in the current user's scope; do not expose out-of-scope forms. |
| CAP-1 publication threshold: at least one section and question; choice questions need two alternatives | No publish surface in this slice | Deferred; no publish action or readiness gate appears in this editor. Track under the E01 ticket before publication work. |
| INV-10, INV-11 and INV-12: preserve published versions while a new version is a draft | No version-management surface in this slice | Deferred to later versioning work under E01; no version controls appear in this editor. |
| INV-14: copy a form between teams with separate histories | No copy surface in this slice | Deferred to later copy work under E01; the original form remains outside this editor's scope. |
| CAP-2 through CAP-5: download, responses, response review, field/offline app and client communication | E02 through E05, outside this editor | No UI in this contract; CAP-5 remains parked as defined by the initiative PRD. |

## Information Architecture

| Surface | Reached from | Purpose |
|---|---|---|
| Equipes | Navegação existente “Meus times” | Escolher uma equipe dentro do escopo permitido; gerentes veem equipes que gerenciam e a administração pode acessar todas (CAP-1, INV-1, INV-3). |
| Detalhe da equipe | Selecionar uma equipe | Acessar formulários pelo cartão “Formulários” dentro do contexto da equipe; os dados e membros existentes permanecem neste detalhe. |
| Lista de formulários da equipe | Ação “Ver formulários” no detalhe da equipe | Encontrar os formulários daquela equipe e iniciar um novo rascunho. |
| Editor de formulário | Criar ou abrir um rascunho da equipe | Editar título, descrição, seções e perguntas; índice de seções fica ao lado da seção ativa. Um formulário novo começa com uma seção e uma pergunta em branco, não obrigatória. |
| Prévia | Ação “Pré-visualizar” no editor | Conferir o formulário como preenchido, sem publicar ou disponibilizar para técnicos (CAP-1, INV-8). |

O usuário escolheu abrir formulários dentro do detalhe da equipe, usar índice de seções no mobile e editar perguntas dentro do próprio cartão. O editor oferece salvamento explícito. Sair com alterações pendentes abre uma confirmação com “Salvar rascunho”, “Descartar” e “Continuar editando”. A prévia aceita rascunhos incompletos e mostra aviso; os critérios de publicação são posteriores.

→ Composição de referência: [wireframe interativo do cadastro](wireframes/form-editor-wireframe.html).

| Component | Use | Behavioral rules |
|---|---|---|
| Cartão de equipe | Equipes | Mostra nome e quantidade de formulários; abre somente equipes dentro do escopo autorizado. |
| Cartão “Formulários” | Detalhe da equipe | Abre a lista de formulários da equipe atual; não expõe uma entrada global fora do contexto da equipe. |
| Linha de formulário | Lista da equipe | Mostra título e estado do rascunho; abre o editor sem publicar. |
| Índice de seções | Editor | Mantém a seção ativa identificável; permite escolher, adicionar, remover e ordenar seções. |
| Cartão de pergunta | Seção ativa | Expande no próprio editor para configurar tipo, enunciado, obrigatoriedade e campos específicos. |
| Pergunta de escolha | Cartão de pergunta | Permite adicionar e ordenar alternativas; múltipla escolha permite selecionar qualquer quantidade (CAP-1). |
| Pergunta de imagem | Cartão de pergunta | Aceita uma imagem na resposta; também permite imagem no enunciado (CAP-1). |
| Escala | Cartão de pergunta | Usa valores de 1 a 5 e rótulos configuráveis; estrelas representam avaliação positiva e severidade representa dano ou nível negativo. A severidade inicia com Leve, Menor, Média, Maior e Extrema (CAP-1). |
| Cabeçalho do editor | Editor | Mantém equipe, estado do rascunho, “Salvar rascunho” e “Pré-visualizar” visíveis. |
| Ação de salvar rascunho | Editor | Salva somente após ação explícita; mostra alterações não salvas, andamento, sucesso ou erro. |
| Aviso de estado | Equipes, lista, editor e prévia | Explica carregamento, erro, falta de conexão, rascunho incompleto ou acesso negado sem depender apenas de cor. |
| Diálogo de saída | Editor | Oferece salvar, descartar ou continuar editando; falha ao salvar mantém a pessoa no editor. |
| Folha de prévia | Prévia | Mostra título, descrição, seções e perguntas como serão apresentadas, sem ação de publicação. |

## Voice and Tone

Português direto, com nomes de ação previsíveis. O editor não promete publicação nem disponibilidade offline.

| Do | Don't |
|---|---|
| “Adicionar pergunta”, “Adicionar seção”, “Salvar rascunho”, “Pré-visualizar” | “Publicar” ou “Enviar para técnicos” nesta entrega |
| “Não foi possível salvar. Suas alterações continuam na tela; tente novamente.” | “Erro desconhecido” sem explicar o que aconteceu |
| “Há alterações não salvas. Salvar, descartar ou continuar editando?” | Sair silenciosamente e perder alterações |
| “Prévia disponível. Volte ao editor para completar os campos que faltam.” | Bloquear a prévia com regras que só valem para publicação |

## Component Patterns

Os padrões de índice, cartões e salvamento definidos na [Information Architecture](#information-architecture) aplicam-se a todas as seções. Todos os seis tipos de pergunta definidos no PRD são selecionáveis: múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre. Os campos do cartão mudam conforme o tipo: alternativas para escolha; rótulos para estrelas/severidade; área de imagem para perguntas de imagem; resposta em texto para texto livre. Nenhum campo de publicação aparece no cabeçalho.

## State Patterns

| State | Surface | Treatment |
|---|---|---|
| Carregando equipes, detalhe, formulários ou rascunho existente | Equipes / Detalhe da equipe / Lista da equipe / Editor | Mostrar “Carregando…”; manter ações indisponíveis até receber os dados. |
| Falha ao carregar equipes, detalhe, formulários ou rascunho | Equipes / Detalhe da equipe / Lista da equipe / Editor | Explicar que os dados não foram carregados e oferecer nova tentativa ou retorno a “Meus times”; não apresentar a falha como uma lista vazia. |
| Nenhuma equipe acessível | Equipes | Explicar que não há equipe disponível; não oferecer criação de formulário sem escopo. |
| Nenhum formulário na equipe | Lista da equipe | Mostrar estado vazio com ação “Criar formulário”. |
| Nova seção sem perguntas | Editor | Explicar como adicionar a primeira pergunta; permitir salvar como rascunho. |
| Prévia sem conteúdo estrutural | Prévia | Mostrar aviso e manter “Voltar ao editor”; não aplicar critérios de publicação nesta entrega. |
| Alterações não salvas | Editor | Manter “Salvar rascunho” disponível e mostrar que há alterações pendentes. |
| Salvamento em andamento | Editor | Desabilitar envios repetidos e informar “Salvando…”. |
| Salvamento concluído | Editor | Confirmar “Rascunho salvo.” |
| Falha ao salvar | Editor | Preservar os dados na tela, mostrar erro e permitir nova tentativa. |
| Sem conexão | Equipes / Detalhe da equipe / Lista da equipe / Editor / Prévia | Não tratar falha de atualização como estado vazio. Manter o editor aberto após falha ao salvar; permitir prévia local de um formulário já aberto; não prometer fila offline. |
| Dados desatualizados | Editor | **[ASSUMPTION]** Não sobrescrever alterações silenciosamente; manter o conteúdo local e informar que o rascunho mudou. A ação de recuperação depende do contrato de versão do backend. |
| Acesso negado ou sessão expirada | Qualquer superfície | Explicar que a equipe não está disponível para a sessão; não revelar dados fora do escopo de acesso. |
| Foco de teclado | Navegação, equipes, detalhe, lista, editor, prévia, diálogo | Manter foco visível e ordem de leitura; oferecer controles de mover para cima/baixo em vez de exigir arrastar. |

## Interaction Primitives

- Selecionar seção no índice abre aquela seção sem esconder a navegação.
- Ações de mover seção/pergunta para cima ou para baixo estão disponíveis por botão e teclado; arrastar não é o único caminho.
- “Salvar rascunho” envia explicitamente as alterações. “Pré-visualizar” não salva nem publica.
- Ao sair com alterações pendentes, manter o foco no diálogo; “Continuar editando” devolve o foco ao controle que iniciou a navegação.
- Na prévia, “Voltar ao editor” mantém os campos atuais, inclusive alterações ainda não salvas.

## Accessibility Floor

Campos têm rótulos persistentes, não apenas placeholders. Botões para adicionar, mover e excluir seções ou perguntas têm nomes acessíveis. Erros são associados ao campo correspondente e anunciados como status. Diálogos devolvem o foco ao controle que os abriu. A interface suporta teclado e não exige arrastar para reordenar. O contrato não declara conformidade formal com WCAG.

## Responsive & Platform

Em tela estreita, o índice vira um seletor de seção no topo do editor; a navegação de perguntas fica em coluna única. A confirmação de saída e a prévia usam páginas/painéis que ocupam a largura disponível, sem modal estreito.

## Inspiration & Anti-patterns

Referências confirmadas pelo usuário: a estrutura familiar de criação do Google Forms e as cores do site da MS Serviços. Usar a referência para orientar a organização do editor, sem reproduzir marca, logotipo ou composição de marketing. Paleta conferida no CSS do site: `#F0CE3D`, `#1D8DC1`, `#1F6F90`, `#F8F8F8` e `#3D4956`.

## Key Flows

### Fluxo 1 — Criar e pré-visualizar formulário por equipe

1. Uma gerente abre “Meus times” e escolhe uma equipe que gerencia. Uma pessoa administradora pode escolher qualquer equipe (CAP-1, INV-1, INV-3).
2. No detalhe da equipe, a pessoa escolhe “Ver formulários”.
3. A lista mostra os formulários daquela equipe; a pessoa escolhe “Novo formulário”.
4. O editor apresenta título, descrição, índice de seções e uma seção/pergunta em branco.
5. A pessoa preenche título e descrição, cria cinco seções e adiciona múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre.
6. A pessoa marca perguntas obrigatórias, define alternativas e rótulos quando aplicável, e organiza seções e perguntas (CAP-1).
7. A pessoa salva o rascunho e abre a prévia. Se houver conteúdo incompleto, a prévia abre e mantém o caminho de volta ao editor.
8. **Resultado:** a pessoa confere o formulário antes de voltar ao editor; nenhum formulário é publicado (INV-8).

Falha: o salvamento falha ou a conexão cai → o editor mantém os dados em tela, explica que o rascunho não foi salvo e permite tentar de novo.
