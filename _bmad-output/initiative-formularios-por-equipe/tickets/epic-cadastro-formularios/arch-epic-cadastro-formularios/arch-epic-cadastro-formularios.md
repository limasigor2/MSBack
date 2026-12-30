---
title: "Arquitetura do épico — Cadastro de formulários"
template: arch-epic
label: "Epic Technical Design"
version: 1.1.0
status: draft
created: "2026-12-30"
updated: "2026-12-30"
sources:
  - "../epic-cadastro-formularios.md"
  - "../prd-epic-cadastro-formularios/prd-epic-cadastro-formularios.md"
  - "../ux-epic-construcao-e-previa/ux-epic-construcao-e-previa.md"
  - "../ux-epic-construcao-e-previa/EXPERIENCE.md"
  - "../ux-epic-construcao-e-previa/DESIGN.md"
  - "../ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html"
  - "../../../initiative-formularios-por-equipe.md"
  - "../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md"
---

# Arquitetura do épico — Cadastro de formulários

## Table of Contents

- [Contexto e arquitetura herdada](#context-and-inherited-spine)
- [Código existente](#codebase-grounding)
- [Contratos entre recortes](#story-seam-contracts)
- [Dados e migrações](#data-schema-and-migrations)
- [Componentes e estados](#component-and-state-flows)
- [Invariantes e decisões](#invariants-and-decisions)
- [Stack](#stack)
- [Impacto e itens posteriores](#spine-impact-and-deferred)
- [Questões abertas](#open-questions)

## Context and inherited spine

O [épico](../epic-cadastro-formularios.md) e seu [PRD](../prd-epic-cadastro-formularios/prd-epic-cadastro-formularios.md) governam construção, prévia, conflito e, posteriormente, publicação e cópia. O [PRD da iniciativa](../../../prd-formularios-por-equipe/prd-formularios-por-equipe.md) governa os limites entre capacidades. Não há arquitetura da iniciativa ou de épico irmão encontrada nesta árvore; este documento não altera uma arquitetura pai.

Na primeira entrega, **cenário mínimo (OKR-1)** exige que todos os 3 a 5 participantes concluam, com ajuda permitida, a criação e a prévia de cinco seções com os seis tipos de pergunta. A linha de base e as faixas superiores não foram definidas. O backend é a autoridade dos dados e das permissões; React mantém o trabalho não salvo em memória. A API e o banco do monólito existente delimitam a operação. Registrar falhas e conflitos com identificadores técnicos, sem conteúdo de formulário, tokens ou imagens; não há orçamento numérico de latência ou volume aprovado.

**Acesso por equipe (INV-1 e INV-3)** é obrigatório desde o primeiro acesso. **Publicação explícita (INV-8)** e **preservação de versões (INV-10 a INV-12)** limitam a evolução posterior. **Histórico separado na cópia (INV-14)** impede mover ou compartilhar a identidade do original. Prévia não salva nem publica; publicação, cópia, download, respostas e aplicativo de campo não entram na primeira entrega.

## Codebase grounding

| Existente | Evidência e consequência |
| --- | --- |
| Identidade e papéis | [Segurança](../../../../../back/src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java) usa JWT e rejeita pessoa inativa; [pessoa](../../../../../back/src/main/java/com/ntr/MSForm/people/Person.java) tem papel e estado persistidos. O token não substitui verificação de vínculo atual. |
| Escopo de equipe | [TeamService](../../../../../back/src/main/java/com/ntr/MSForm/teams/TeamService.java) verifica gerente ativo e vínculo ativo; `getForUser` também retorna resumo para técnico, portanto não é uma autorização suficiente para formulários. O serviço de formulários precisa de uma operação compartilhada específica de gerente/admin. |
| Acesso administrativo | [API administrativa de equipes](../../../../../back/src/main/java/com/ntr/MSForm/teams/api/AdminTeamController.java) lista todas as equipes; [API de gerente](../../../../../back/src/main/java/com/ntr/MSForm/teams/api/ManagerTeamController.java) lista vínculos. `GET /api/teams` não é lista administrativa. |
| Interface | [App](../../../../../front/src/App.tsx) envia ADMIN a Pessoas e MANAGER a [TeamDashboard](../../../../../front/src/TeamDashboard.tsx); administração ainda não tem navegação de equipes. [Serviço de equipes](../../../../../front/src/services/teams.ts) usa bearer e diferencia falhas HTTP. Adaptar navegação e listagem para administração, sem reutilizar operações de gerente como se fossem administrativas. |
| Dados e erros | [Migração V1](../../../../../back/src/main/resources/db/migration/V1__create_people_and_team_memberships.sql) usa PostgreSQL e vínculos; [configuração](../../../../../back/src/main/resources/application.yaml) usa Flyway e Hibernate sem gerar esquema. [ApiExceptionHandler](../../../../../back/src/main/java/com/ntr/MSForm/api/ApiExceptionHandler.java) retorna `status`, `error`, `message`. |
| Verificação | [Testes de equipes](../../../../../back/src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java) usam Spring Boot, RestTestClient e perfis de teste. Há H2 para testes; executar também concorrência real contra PostgreSQL antes de entregar. |

O [wireframe](../ux-epic-construcao-e-previa/wireframes/form-editor-wireframe.html) é demonstrativo, não implementação nem fonte superior ao PRD: por exemplo, sua restrição à remoção da última seção não deve virar regra do produto.

## Story seam contracts

Os endpoints abaixo são **proposta técnica deste épico**, ainda não implementada. Usam JSON UTF-8 e bearer existente. `{teamId}` é `long` da equipe; `{formId}` é UUID gerado pelo cliente ao iniciar um formulário, mantido até confirmação. O UUID não cria registro nem autoriza acesso. Usar ambos os IDs na consulta e confirmar a associação no servidor.

| Operação | Contrato da primeira entrega |
| --- | --- |
| `GET /api/teams/{teamId}/forms` | Após autorização, `200` com lista de `{id, title, status}`; `status` é `DRAFT` nesta entrega. Lista vazia é `[]`, nunca substituto de falha. UI exibe título vazio como **Sem título**, sem gravar esse texto. |
| `GET /api/teams/{teamId}/forms/{formId}/draft` | `200` com envelope abaixo e cabeçalho `ETag` forte e opaco. Não usar cache para substituir a leitura atual na recuperação. |
| `PUT /api/teams/{teamId}/forms/{formId}/draft` | Envia documento completo. Primeiro salvamento usa `If-None-Match: *`; após leitura ou salvamento usa exatamente o `ETag` recebido em `If-Match`. `201` na criação, `200` na atualização; ambos retornam envelope e novo `ETag`. A pré-condição e a gravação são atômicas. |

O envelope de resposta é `{ "id": "<uuid>", "teamId": 1, "status": "DRAFT", "document": { ... } }`. O corpo de `PUT` é somente `{ "document": { ... } }`; equipe, estado e revisão vêm do servidor. Campos ordenados são arrays: `document = {title: string, description: string, sections: Section[]}`; `Section = {id: uuid, title: string, questions: Question[]}`. `Question = {id: uuid, type: "MULTIPLE_CHOICE" | "SINGLE_CHOICE" | "IMAGE" | "STARS" | "SEVERITY" | "TEXT", prompt: string, promptImage: Image | null, required: boolean, options: Option[], scaleLabels: string[]}`; `Option = {id: uuid, label: string}`. IDs de seção, pergunta e alternativa são gerados no cliente e preservados ao reordenar; são únicos dentro do documento. A ordem dos arrays é a ordem de apresentação. `options` é usado por escolhas; `scaleLabels` contém cinco rótulos, na ordem 1–5, para escalas; demais tipos usam arrays vazios. `Image = {mediaType: string, dataBase64: string}` representa os bytes da imagem do enunciado, não uma resposta do técnico. Ausência de imagem é `null`.

O editor inicializa uma seção e uma pergunta em branco não obrigatória; o tipo inicial pode seguir o wireframe, sem criar requisito de produto. Inicializa severidade com `["leve", "menor", "média", "maior", "extrema"]`, editáveis. Texto vazio, arrays vazios e escolhas incompletas são válidos em rascunhos. O servidor valida apenas estrutura, tipos, IDs e integridade de imagens, não os critérios de publicação. Não criar resposta, baixar arquivo nem persistir escolhas da prévia.

**Imagens embutidas:** o usuário aceitou guardar a imagem do enunciado no documento, codificada em Base64, para gravar imagem e texto em uma transação e recuperar o rascunho sem serviço externo. Cada imagem tem no máximo 1 MB de bytes decodificados; **[ASSUMPTION: unidade decimal]** para implementação, 1 MB corresponde a 1.000.000 bytes. O servidor decodifica e verifica tamanho, conteúdo e tipo de imagem antes de gravar; não confia em extensão ou MIME informado. A UI mantém arquivo e edição local se a validação ou transporte falhar. Os formatos aceitos ainda precisam ser definidos. Limites de requisição devem considerar a expansão Base64 e o restante do documento, sem recusar uma imagem válida apenas por causa dessa expansão. Retornos de limite devem ser explícitos, sem truncar dados. Não publicar conteúdo em URL anônima. Um eventual armazenamento de mídia separado exige preservar a atomicidade observável e o acesso por equipe.

| Resultado | Tratamento |
| --- | --- |
| `400` | JSON ou estrutura inválida; formato `ApiError` existente; não descartar edição. |
| `401` | Sessão inválida; informar e preservar o editor em memória enquanto aberto. |
| `403` | Equipe indisponível para a sessão; sem revelar conteúdo. Para gravação em equipe inativa já autorizada, usar `error: "team_inactive"` e preservar a edição. |
| `404` | Formulário inexistente na equipe autorizada; não consultar por ID global antes da autorização. |
| `412` | Pré-condição não satisfeita, inclusive criação cujo ID já exista; nenhum conteúdo foi gravado. Iniciar recuperação; não devolver conteúdo da outra versão no erro. |
| `428` | Ausência de pré-condição obrigatória; nenhuma gravação. |
| `413`, falha de rede ou `5xx` | Mostrar falha ou resultado não confirmado, manter edição e oferecer nova tentativa ou recuperação conforme abaixo. |

Usar somente uma pré-condição por `PUT`: `If-None-Match: *` para criar, `If-Match` com um único ETag forte para atualizar; rejeitar combinações, curingas de atualização e formatos inválidos com `400`. Nunca atualizar sem condição. O servidor incrementa revisão mesmo para gravação de conteúdo igual. O cabeçalho de resposta não é a versão de publicação.

**Resultado não confirmado:** se a resposta de `PUT` se perder, manter a cópia enviada, o identificador, a base e as edições feitas durante a requisição. Antes de repetir, consultar o mesmo recurso. Se o conteúdo salvo corresponder exatamente ao snapshot enviado, adotar o novo ETag e preservar como pendentes as edições posteriores; caso contrário, recuperar por conflito sem sobrescrever. Se `GET` retornar `404` após tentativa de criação, repetir a criação condicional com o mesmo ID. Se a repetição voltar a retornar `412` e o recurso continuar indisponível, interromper a repetição automática e informar a falha sem perder o conteúdo. Se a leitura falhar ou acesso for negado, manter conteúdo e informar; não criar outro ID nem declarar sucesso. Isso também evita duplicatas após resposta de criação perdida.

Para equipes ativas, autorizar administração ativa ou gerente ativo com vínculo ativo, para cada lista, leitura e gravação. Em equipe inativa, o usuário confirmou permitir consulta, sem edição: os mesmos usuários autorizados podem listar e ler, mas não criar nem salvar. O backend retorna `403` com `error: "team_inactive"` ao tentar gravar em uma equipe inativa autorizada; o editor informa a restrição e preserva o trabalho local. Técnico é negado. Validar o papel persistido além das claims; revogação de vínculo deve impedir a próxima operação. Em gravação, serializar a validação de vínculo e estado da equipe com a mudança de equipe/vínculo na mesma transação usando a mesma ordem de bloqueio da gestão de equipes; mudança de papel/desativação deve ter proteção transacional equivalente. Ocultar dados quando o escopo não confere.

### Dependências dos recortes

| Recorte do PRD | Depende de | Contrato ou limite |
| --- | --- | --- |
| Construir e pré-visualizar | Gestão de equipes; identidade; autorização; dados e API acima | Primeiro salvamento só após ação explícita; prévia local; acesso administrativo e testes do cenário mínimo. A proteção de pré-condições do servidor já é obrigatória, mesmo antes de existir toda a UI de recuperação. |
| Proteger alterações concorrentes | Construir e pré-visualizar; ETag e escrita condicional atômica | Recuperação local abaixo; entregar junto com a primeira entrega, pois o PRD inclui a jornada de conflito nessa entrega. Os recortes podem ser desenvolvidos em ordem, mas o primeiro não é liberado sem o segundo. |
| Publicar e revisar depois | Rascunho persistido e concorrência; regras de publicação do PRD | Versão publicada imutável; novo rascunho; publicação explícita. Não especificar endpoints futuros nem regras adicionais agora. |
| Copiar depois | Identidade de formulário/equipe e autorização nos dois contextos; contrato de versões publicadas quando a origem envolver publicação | Novo formulário e histórico isolados; não mover o original. Detalhes de cópia aguardam produto. |

## Data schema and migrations

**[ASSUMPTION: esquema mínimo]** Nova migração Flyway, sem alterar V1: `forms(id UUID PRIMARY KEY, team_id BIGINT NOT NULL REFERENCES teams(id))`, índice em `team_id`; `form_drafts(form_id UUID PRIMARY KEY REFERENCES forms(id), document TEXT NOT NULL, revision BIGINT NOT NULL)`. O documento serializado é o contrato acima; `revision` é revisão de concorrência, não versão publicada. Criar os dois registros na mesma transação; listar somente formulários com rascunho persistido. O `PUT` condicional usa comparação e incremento de `revision` em uma única atualização SQL, com contagem de linhas verificada; alternativamente bloqueio transacional equivalente. A criação usa unicidade do UUID e tratamento de disputa. `ETag` é representação opaca da revisão, validada no servidor.

```mermaid
erDiagram
    teams ||--o{ forms : possui
    forms ||--|| form_drafts : possui
```

Uma migração futura introduzirá identidade própria e conteúdo imutável de cada versão publicada, sem substituir registros que respostas offline possam referenciar. Enquanto novo rascunho existe, manter a referência à versão publicada anterior. A cópia criará novo `forms.id` e associação à equipe de destino; respostas futuras referenciam a identidade e versão corretas. Estas são restrições de evolução, não tabelas ou APIs de respostas antecipadas. Backup antes da migração; reversão de código não deve apagar dados novos. Restauração e migração de dados de versões requerem plano antes da entrega posterior.

## Component and state flows

```mermaid
sequenceDiagram
    participant A as Editor A
    participant B as Editor B
    participant API as Backend
    A->>API: GET rascunho
    API-->>A: documento, ETag r1
    B->>API: GET rascunho
    API-->>B: documento, ETag r1
    A->>API: PUT com If-Match r1
    API-->>A: documento salvo, ETag r2
    B->>API: PUT com If-Match r1
    API-->>B: 412, sem escrita
    B->>B: preservar snapshot local
    B->>API: GET versão atual
    API-->>B: documento, ETag r2
    B->>B: comparar e reaplicar manualmente
    B->>API: PUT com If-Match r2
    API-->>B: sucesso ou novo 412
```

O estado React separa `base` e ETag carregados, `working` editável, snapshot enviado, `originalReference` imutável e, em conflito repetido, snapshots do trabalho reaplicado. Ao receber `412`, congelar o `working` antes de buscar a versão atual. Somente após `GET` bem-sucedido trocar a base editável; manter original e trabalho reaplicado visíveis para comparação, com controles acessíveis. Novo `412` preserva ambos e acrescenta o trabalho corrente; não mesclar automaticamente. Se `GET` falhar, manter tudo visível e oferecer nova tentativa. Após salvar a recuperação, manter referência original até descarte confirmado ou saída. Sem garantia após recarga ou fechamento inesperado.

Salvar envia snapshot e bloqueia envio duplicado. Se permitir edição durante a requisição, alterações posteriores não são marcadas como salvas na resposta. Prévia lê `working`, permite múltipla seleção e avisa sobre incompletude; voltar não muda estado. Saída com alterações oferece salvar, descartar ou continuar; salvar com falha ou conflito mantém o editor aberto. Se houver referência, avisar antes de sair mesmo sem alterações; confirmar antes de descartá-la. Tratar navegação interna, logout e expiração de sessão sem desmontar silenciosamente o editor; aviso nativo de navegador em fechamento/recarga é limitado pelo navegador e não garante recuperação.

## AI and probabilistic boundaries

Não aplicável: este épico não introduz componente de IA ou inferência probabilística.

## Invariants and decisions

### AD-1 — Autorização no backend

- **Binds:** acesso por equipe (INV-1, INV-3; E01-REQ-01, E01-REQ-02).
- **Prevents:** acesso por técnico, vínculo removido ou troca de identificador.
- **Rule:** O backend verifica identidade ativa, papel atual e vínculo ativo em cada operação. Administração ativa acessa todas as equipes; gerente ativo acessa somente as equipes que gerencia.
- **Why:** Filtros React e o resumo compartilhado de equipe não são fronteiras de autorização.

### AD-2 — Rascunho e revisão condicional

- **Binds:** salvamento explícito e persistência (E01-REQ-17, E01-REQ-20, E01-REQ-25, E01-REQ-61, E01-REQ-64).
- **Prevents:** sobrescrita silenciosa e duplicação após confirmação perdida.
- **Rule:** O backend grava o documento completo apenas quando a pré-condição corresponde à revisão corrente. O cliente conserva o mesmo ID na repetição do primeiro salvamento.
- **Why:** A comparação ocorre no banco, não em memória de uma instância.

### AD-3 — Recuperação manual preservada

- **Binds:** recuperação de conflito (E01-REQ-21 a E01-REQ-27, E01-REQ-42, E01-REQ-44, E01-REQ-45, E01-REQ-49, E01-REQ-59 e E01-REQ-60).
- **Prevents:** perda de referência ou do trabalho reaplicado em conflito repetido.
- **Rule:** O editor mantém snapshots locais e abre a versão salva como base editável. O editor só descarta a referência original após confirmação ou saída.

### AD-4 — Evolução sem modificar publicados

- **Binds:** publicação explícita e continuidade (INV-8, INV-10 a INV-12; E01-REQ-29 a E01-REQ-33, E01-REQ-43).
- **Prevents:** disponibilizar rascunho e alterar a versão usada por respostas offline.
- **Rule:** A entrega posterior publica uma versão imutável apenas por ação explícita. A edição posterior cria outro rascunho e preserva a versão publicada anterior.

### AD-5 — Cópia com identidade própria

- **Binds:** histórico separado (INV-14; E01-REQ-34, E01-REQ-35, E01-REQ-58).
- **Prevents:** transferência da origem ou mistura de históricos.
- **Rule:** A cópia futura recebe identidade de formulário distinta e pertence à equipe de destino. O backend preserva o original e seu histórico.

**Verificação dos limites:** AD-1 a AD-5 não adicionam exigências ao cenário mínimo; AD-2 e AD-3 mantêm salvamento e recuperação necessários para os 3 a 5 participantes. Não há meta numérica Good disponível para comparação. AD-4 e AD-5 preservam as invariantes posteriores e não introduzem publicação ou cópia na primeira entrega.

### Portas de verificação

1. Integração: ADMIN ativo, gerente vinculado, gerente de outra equipe, técnico e pessoa desativada; tentar lista, leitura e escrita com IDs trocados e vínculo revogado, sem vazamento. Em equipe inativa, confirmar consulta autorizada e recusa de criação e salvamento; adaptar a interface para o resumo retornado a gerente, que não satisfaz o `getTeam` atual.
2. Persistência: rascunho sem título, sem seção/pergunta e escolha incompleta; todos os tipos, ordem, rótulos e imagem sobrevivem ao recarregamento. Aceitar imagem válida de até 1.000.000 bytes e recusar imagem maior sem descartar a edição; testar expansão Base64. Prévia não produz chamadas de gravação.
3. Concorrência no PostgreSQL: duas sessões e duas abas partem da mesma revisão; exatamente um `PUT` concorrente tem sucesso; o outro recebe `412`. Verificar pré-condição ausente, criação concorrente e resposta perdida no primeiro salvamento e na atualização.
4. React: conflito repetido, referência após salvar e descarte confirmado; falha e repetição de `GET`; edição durante salvamento; falha na saída, logout e expiração. Dados permanecem visíveis enquanto o editor permanece aberto.
5. Avaliação observada: registrar conclusão individual dos 3 a 5 participantes com cinco seções e seis tipos; todos concluem, ajuda permitida. Publicação, cópia e respostas não contam como pré-requisitos da primeira entrega.
6. Antes de publicação/cópia: testar validação mínima de publicação, imutabilidade, continuidade da versão anterior e isolamento entre original e cópia.

## Stack

| Componente | Versão verificada no manifesto |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.0 |
| React | `^19.3.1` |
| TypeScript | `^6.0.3` |
| PostgreSQL / Flyway | Dependências existentes; versões não fixadas no manifesto inspecionado |

As versões React e TypeScript são faixas do manifesto, não versões instaladas verificadas. Não é proposta dependência nova.

## Spine impact and deferred

Não há índice de contratos de arquitetura pai a atualizar. A API acima é uma interface interna dos recortes deste épico; não estabelece contrato de download ou respostas para outros épicos, portanto não antecipa um `contract.yaml` para consumidores futuros. O épico de disponibilização deverá definir seu contrato sobre versões publicadas quando for detalhado.

Detalhes de componentes, nomes de classes, implementação da migração e testes ficam para as histórias. Escala visual de 4 px segue hipótese do [design](../ux-epic-construcao-e-previa/DESIGN.md). Publicação, cópia e regras adicionais seguem posteriores; nenhuma alteração no PRD ou ticket pai é proposta.

## Open questions

| Questão | Responsável e momento |
| --- | --- |
| Quais formatos de imagem serão aceitos e qual limite total de requisição acomoda documentos com múltiplas imagens? O usuário definiu no máximo 1 MB por imagem, mas não definiu os formatos. | Produto, frontend e operações, antes da implementação de imagem. |
| Quais regras adicionais governam publicação e cópia, incluindo seleção da origem e autorização no destino? | Produto, antes de detalhar os recortes posteriores; não presumir regras além dos invariantes. |
| Que orçamento de carga, latência e retenção é necessário para documentos com imagem? | Operações e responsável técnico, antes de dimensionar ou liberar em produção. |
