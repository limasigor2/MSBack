---
title: "Formulários por equipe com preenchimento offline"
template: prd
label: "Initiative PRD"
version: 1.5.0
status: approved
created: "2026-12-29"
updated: "2026-12-30"
sources:
  - "../../epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md"
  - "../../../back/src/main/java/com/ntr/MSForm/teams/Team.java"
  - "../../../back/src/main/java/com/ntr/MSForm/teams/TeamMembership.java"
  - "../../../back/src/main/java/com/ntr/MSForm/teams/api/ManagerTeamController.java"
  - "../../../front/README.md"
  - "../../../front/package.json"
---

# Formulários por equipe com preenchimento offline

## Table of Contents

- [Problema e usuários](#problema-e-usuários)
- [Objetivos e resultados](#objetivos-e-resultados)
- [Escopo e exclusões](#escopo-e-exclusões)
- [Invariantes](#invariantes)
- [Conceitos e integrações](#conceitos-e-integrações)
- [Jornadas](#jornadas)
- [Matriz de capacidades](#matriz-de-capacidades)
- [Mapa de épicos](#mapa-de-épicos)
- [Decisões pendentes e riscos](#decisões-pendentes-e-riscos)

## Problema e usuários

Técnicos trabalham em campo e às vezes não têm acesso à internet. A iniciativa busca permitir que preencham formulários cadastrados mesmo sem conexão; o aplicativo ainda não foi construído.

Gerentes e administração criam formulários; técnicos respondem; gerentes analisam respostas. A comunicação ao cliente está estacionada e não é necessária agora. O leitor deste documento é quem planeja e implementa essa iniciativa.

O [épico de gestão de equipes](../../epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md) trata equipes, pessoas e permissões, mas exclui formulários do seu escopo.

## Objetivos e resultados

- **OKR-1 — Trabalho em campo:** Possibilitar o preenchimento offline em campo e a posterior análise das respostas.
- Criação, envio de respostas e consulta por equipe compõem o fluxo da iniciativa, mas envio e consulta ficam fora da primeira entrega.
- Na primeira entrega, administradores, gerentes e desenvolvedores avaliarão a criação de formulários. A linha de base atual é desconhecida.
- Para a aceitação mínima, de 3 a 5 gerentes e administradores participarão de um cenário de criação e prévia de um formulário com cinco seções e todos os tipos de pergunta. Todos os participantes devem concluir o cenário; ajuda é permitida. A publicação fica para depois da primeira entrega.
- A medida qualitativa do resultado offline é conseguir responder um formulário e sincronizar a resposta depois. A linha de base e as metas numéricas bom e excelente ainda precisam ser acordadas.

## Escopo e exclusões

- Um formulário está ligado a uma equipe.
- O formulário possui título e descrição.
- Formulários podem ter várias seções; seções podem ter várias perguntas.
- Tipos informados: múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre. Uma resposta a uma pergunta de imagem contém uma única imagem; imagens também podem integrar o enunciado. Severidade pode representar dano ou algo negativo; estrelas podem representar uma avaliação positiva. As escalas de estrelas e severidade têm valores fixos de 1 a 5 e rótulos configuráveis pelo criador. Os rótulos padrão de severidade são: 1 leve, 2 menor, 3 média, 4 maior e 5 extrema.
- O formulário passa por rascunho e publicação explícita antes de ficar disponível para download pelos técnicos.
- Para publicar, o formulário deve conter pelo menos uma seção e uma pergunta; cada pergunta de escolha deve ter pelo menos duas alternativas.
- Alterar um formulário publicado gera um novo rascunho que exige publicação explícita; a versão anterior continua disponível enquanto o novo rascunho não é publicado.
- Gerentes criam e consultam formulários e respostas apenas das equipes que gerenciam; a administração tem acesso a todas as equipes.
- Primeira entrega: backend e frontend de construção e prévia de formulários. Publicação, disponibilização para download, recebimento e consulta de respostas ficam para entregas posteriores. O aplicativo de campo também será feito depois.
- Em entrega posterior, o backend deve receber e armazenar respostas, incluindo imagens.
- Um técnico pode enviar várias respostas para o mesmo formulário.
- Cada preenchimento tem um UUID para distinguir um novo preenchimento do reenvio do mesmo preenchimento e evitar duplicatas.
- O servidor recusa respostas incompletas em perguntas obrigatórias ou incompatíveis com a versão preenchida.
- Após envio bem-sucedido, basta permitir um novo preenchimento. O aplicativo futuro pode manter pelo menos dois rascunhos de preenchimento.
- O aplicativo futuro deve manter preenchimentos recusados no aparelho para correção e reenvio.
- O aplicativo futuro deve baixar e atualizar formulários automaticamente quando houver conexão e também por solicitação do técnico.
- O aplicativo futuro deve enviar respostas pendentes automaticamente quando houver conexão e também por solicitação do técnico, sujeito às regras de acesso.
- O preenchimento deve registrar sua data.
- A consulta de respostas deve ter visualização simples, com data do preenchimento, perguntas, respostas e imagens. Não é necessário retirar de circulação um formulário publicado nesta entrega.
- Gerentes que atualmente gerenciam a equipe podem consultar todas as respostas enviadas de seus formulários, independentemente de qual gerente as criou ou analisou.
- Quando um gerente deixa de gerenciar uma equipe ativa, perde o acesso às respostas dessa equipe; os gerentes atuais mantêm acesso ao histórico.
- Respostas pendentes anteriores à desativação de uma equipe devem poder ser enviadas. A administração e os gerentes vinculados devem poder consultar o histórico da equipe inativa. Essas exceções precisam ser conciliadas com as regras do épico de gestão de equipes.
- Quando um formulário for copiado para outra equipe, o formulário original continua disponível para a equipe anterior responder e consultar suas respostas; a cópia usa um histórico separado para a nova equipe.
- A associação das respostas a clientes ou atendimentos fica para depois.
- A comunicação ao cliente não é necessária agora e fica estacionada fora da entrega atual. Se for priorizada depois, outro PRD definirá o uso de Gmail, o conteúdo e a resposta automática.

## Invariantes

- **INV-1 — Formulários do gerente:** O backend deve permitir que um gerente crie e consulte formulários somente das equipes que gerencia.
- **INV-2 — Respostas do gerente:** O backend deve permitir que um gerente consulte respostas somente das equipes que gerencia.
- **INV-3 — Acesso da administração:** O backend deve permitir que a administração acesse formulários e respostas de todas as equipes.
- **INV-4 — Download do técnico:** O backend deve permitir que um técnico baixe somente formulários de equipes às quais pertence.
- **INV-5 — Identidade da resposta:** O backend deve associar cada resposta ao técnico que a enviou.
- **INV-6 — Versão respondida:** Quando um técnico envia uma resposta, o backend deve preservá-la associada à versão do formulário que o técnico baixou.
- **INV-7 — Alteração offline:** Se um formulário mudou depois que o técnico o baixou, o backend deve validar a resposta pela versão baixada e aceitar a resposta válida, sujeita às regras de acesso aplicáveis.
- **INV-8 — Publicação explícita:** O backend deve disponibilizar o formulário para download pelos técnicos somente após publicação explícita.
- **INV-9 — Respostas após remoção:** Se um técnico for removido de uma equipe, o backend deve negar o envio de respostas pendentes daquela equipe e o acesso aos recursos da equipe.
- **INV-10 — Versões preservadas:** Quando um formulário publicado é alterado, o backend deve gerar uma nova versão e preservar a versão anterior para respostas offline.
- **INV-11 — Nova versão em rascunho:** Quando um formulário publicado é alterado, o backend deve iniciar a nova versão como rascunho.
- **INV-12 — Continuidade da versão publicada:** Enquanto uma nova versão estiver em rascunho, o backend deve manter disponível a versão publicada anterior.
- **INV-13 — Conta desativada:** O backend deve bloquear o envio de respostas pendentes enquanto a conta do técnico estiver desativada.
- **INV-14 — Cópia entre equipes:** Se um formulário for copiado para outra equipe, o backend deve manter o formulário original e seu histórico disponíveis para a equipe anterior e associar as respostas da cópia a um histórico separado da nova equipe.
- Demais regras de acesso, disponibilidade offline e preservação de respostas: a definir.

## Conceitos e integrações

| Conceito | Entendimento inicial |
| --- | --- |
| Equipe | Vínculo de um formulário e referência para acesso de gerentes; já existe no backend. |
| Formulário | Conjunto de seções associado a uma equipe. |
| Seção | Agrupa perguntas de um formulário. |
| Pergunta | Item de um dos tipos informados. |
| Resposta | Informação preenchida por um técnico e analisada por gerente. |
| Cliente | Destinatário do e-mail enviado por gerente; vínculo com formulários e respostas a definir. |

O backend possui entidades de [equipe](../../../back/src/main/java/com/ntr/MSForm/teams/Team.java) e [vínculo de pessoa com equipe](../../../back/src/main/java/com/ntr/MSForm/teams/TeamMembership.java). A [API de equipe para gerentes](../../../back/src/main/java/com/ntr/MSForm/teams/api/ManagerTeamController.java) identifica o usuário autenticado. Já existe um [frontend React](../../../front/README.md); o aplicativo offline ainda não existe.

## Jornadas

1. Gerente ou administração cria um rascunho de formulário associado a uma equipe e o publica explicitamente.
2. Técnico sincroniza o aplicativo antes de sair para campo para obter o novo formulário.
3. Técnico preenche o formulário em campo, inclusive quando não há acesso à internet.
4. Ao chegar a um local com internet, o técnico envia a resposta identificada ao servidor. O servidor valida a resposta pela versão baixada, mesmo se o formulário mudou.
5. Gerente analisa respostas da equipe que gerencia. A comunicação posterior ao cliente será definida em outro PRD.

O aplicativo ainda não existe e fica para depois desta entrega. O funcionamento do envio do e-mail precisa ser esclarecido.

## Matriz de capacidades
| ID | Capacidade | Épico responsável | Objetivo |
| --- | --- | --- | --- |
| **CAP-1 — Construção e publicação** | Criar, visualizar e publicar formulários por equipe. | E01 | OKR-1 |
| **CAP-2 — Sincronização e envio** | Disponibilizar versões para download e receber respostas. | E02 | OKR-1 |
| **CAP-3 — Consulta de respostas** | Permitir análise por gerentes e administração. | E03 | OKR-1 |
| **CAP-4 — Trabalho offline** | Preencher formulários em campo sem conexão. | E04 | OKR-1 |
| **CAP-5 — Comunicação ao cliente** | Apoiar o envio de informações ao cliente; estacionado, não necessário agora. | E05 | OKR-1 |

## Mapa de épicos

Divisão confirmada: cadastro, disponibilização e recebimento, consulta, aplicativo de campo e comunicação ao cliente.

### E01: Cadastro de formulários

**CAP-1; OKR-1.** Gerentes e administração organizam e pré-visualizam formulários por equipe e, em entrega posterior à primeira, publicam versões. A primeira entrega inclui o frontend de construção. Depende da gestão existente de equipes.

Detalhes para este épico:

- Rascunho e publicação explícita; alterações de formulário publicado geram novo rascunho.
- Formulário com título e descrição, associado a uma equipe.
- Perguntas de múltipla escolha, escolha única, imagem, estrelas, severidade e texto livre; imagens no enunciado e nas respostas, com uma imagem por resposta de imagem; escalas de estrelas e severidade de 1 a 5 com rótulos configuráveis.
- O criador define perguntas obrigatórias ou opcionais e ordena seções e perguntas.
- O criador define as alternativas; perguntas de escolha precisam de pelo menos duas alternativas para publicação. Em múltipla escolha, o técnico pode selecionar quantas alternativas quiser.
- Para publicação, o formulário precisa de pelo menos uma seção e uma pergunta.

### E02: Disponibilização e recebimento

**CAP-2; OKR-1.** O backend disponibiliza versões para download e recebe respostas. Depende das versões publicadas de E01 e do contrato de acesso e envio.

Detalhes para este épico: cada preenchimento tem um UUID e uma data; reenviar o mesmo preenchimento não deve criar duplicata. O servidor valida as perguntas obrigatórias e a compatibilidade com a versão preenchida.

### E03: Consulta de respostas

**CAP-3; OKR-1.** Gerentes consultam respostas das equipes que gerenciam; a administração acessa todas as equipes. Depende das respostas recebidas em E02.

Detalhes para este épico: visualização simples com data do preenchimento, perguntas, valores respondidos e imagens.

### E04: Aplicativo de campo — posterior

**CAP-4; OKR-1.** Técnicos baixam formulários, respondem offline e enviam respostas quando há conexão. O aplicativo será feito depois e depende da API em E02.

Detalhes para este épico: pelo menos dois rascunhos simultâneos; preenchimentos recusados permanecem no aparelho para correção; após envio bem-sucedido, basta permitir novo preenchimento. O download e a atualização de formulários e o envio de respostas pendentes ocorrem automaticamente quando houver conexão e também por solicitação do técnico.

### E05: Comunicação ao cliente — estacionado

**CAP-5; OKR-1.** Gerentes enviam informações a clientes. Não é necessário agora; se priorizado, o funcionamento e o conteúdo serão definidos em outro PRD. Depende da consulta em E03.

Detalhes para este épico, se retomado: outro PRD definirá o uso de Gmail, o conteúdo enviado e o funcionamento da resposta automática ao cliente. Associação a cliente ou atendimento fica para depois.

Primeiro recorte escolhido: cadastro e prévia de formulários, como parte de E01. A publicação e os demais épicos ficam para entregas posteriores.

## Decisões pendentes e riscos

Decisões registradas em 2026-12-30:

- **OQ-2 — Remoção da equipe:** Não permitir o envio de respostas pendentes após a remoção do técnico da equipe; aplicar a negação de acesso definida no épico de gestão de equipes.
- **OQ-4 — Comunicação:** Gmail, resposta automática e conteúdo ao cliente não são necessários agora; E05 fica estacionado.
- **OQ-5 — Rótulos de severidade:** Os rótulos padrão são 1 leve, 2 menor, 3 média, 4 maior e 5 extrema; o criador pode configurá-los.
- **OQ-6 — Cópia entre equipes:** A equipe original mantém o formulário e seu histórico; a cópia inicia um histórico separado na nova equipe.
- **OQ-7 — Medição:** O resultado qualitativo é conseguir responder offline e sincronizar depois.

| Questão ou risco | Responsável e momento |
| --- | --- |
| **OQ-6 — Mudanças de contexto:** Como tratar respostas e histórico quando uma equipe fica inativa e nos demais casos de mudança de equipe, membro ou formulário não cobertos pela regra de cópia? | Gerente e responsáveis pelos épicos afetados, antes de implementar os casos correspondentes. |
| **OQ-7 — Metas de sucesso:** Qual é a linha de base e quais metas numéricas bom e excelente complementam a medida qualitativa do fluxo offline? | Gestão da empresa e equipe de projeto, antes da avaliação de sucesso da iniciativa. |
