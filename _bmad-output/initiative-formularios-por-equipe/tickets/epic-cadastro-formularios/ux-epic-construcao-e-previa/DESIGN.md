---
name: "MS Form — Cadastro de formulários"
description: "Sistema visual para criar e pré-visualizar formulários por equipe."
status: final
updated: "2026-12-30"
colors:
  primary: '#1D8DC1'
  primary-deep: '#1F6F90'
  accent: '#F0CE3D'
  surface-base: '#F8F8F8'
  surface-raised: '#FFFFFF'
  ink-primary: '#3D4956'
  ink-secondary: '#636F7C'
  border: '#EAEAEA'
typography:
  body:
    fontFamily: 'Inter, ui-sans-serif, system-ui, sans-serif'
    fontSize: 14px
    lineHeight: '1.5'
  heading:
    fontFamily: 'Inter, ui-sans-serif, system-ui, sans-serif'
    fontWeight: '650'
rounded:
  sm: 8px
  md: 10px
  lg: 16px
spacing:
  '1': 4px
  '2': 8px
  '3': 12px
  '4': 16px
  '5': 24px
  '6': 32px
---

## Brand & Style

Construtor de formulários claro e familiar, usando as cores institucionais azul e amarelo da MS Serviços. Google Forms é referência de organização e interação, não de identidade visual ou reprodução literal. A referência de cores é o [site da MS Serviços](https://www.msservico.com.br/) e sua [folha de estilos](http://www.msservico.com.br/css/geral.css).

## Colors

- **Azul (`#1D8DC1`)** identifica controles ativos, bordas e ícones; não usar com texto branco pequeno, pois o contraste medido é 3.73:1.
- **Azul profundo (`#1F6F90`)** é o tom de ação principal para botões com texto branco; o contraste medido é 5.62:1.
- **Amarelo (`#F0CE3D`)** é o destaque de marca. Usar em ações ou realces pequenos com texto escuro.
- **Fundo (`#F8F8F8`)** separa a tela de trabalho dos cartões brancos.
- **Texto (`#3D4956`)** e **texto secundário (`#636F7C`)** mantêm a leitura neutra.
- Evitar usar amarelo como fundo de texto longo ou reproduzir fotografia, gradiente de banner e layout promocional do site.

## Typography

O front atual define Inter com fallback para fontes sans-serif do sistema. O editor herda essa pilha; títulos usam peso semibold e rótulos usam corpo de 12–14 px. Não carregar fontes externas.

## Layout & Spacing

Usar uma coluna de trabalho central com largura máxima de 1120 px. Em desktop, o índice de seções fica ao lado do editor; em tela estreita, o índice vira um seletor e o editor ocupa uma coluna. **[ASSUMPTION]** Usar escala de 4 px (`spacing.1` a `spacing.6`) para campos relacionados, cartões e separação entre seções; o front atual não define uma escala compartilhada.

## Elevation & Depth

Cartões usam fundo branco e borda fina sobre o fundo claro. Não usar sombra como único indicador de hierarquia; a seção ativa e o cartão em edição usam borda azul.

## Shapes

Botões usam `rounded.sm`; campos usam `rounded.md`; cartões usam `rounded.lg`. Evitar superfícies em formato de pílula, exceto indicadores de estado pequenos.

## Components

- **Ação primária** — fundo `{colors.primary-deep}`, texto branco, borda `{rounded.sm}`.
- **Destaque de marca** — `{colors.accent}` com texto `{colors.ink-primary}`; não usar em áreas grandes de texto.
- **Cartão de equipe e linha de formulário** — superfície `{colors.surface-raised}`, borda `{colors.border}`, raio `{rounded.md}`; nome e título em `{colors.ink-primary}`, contagem e estado em `{colors.ink-secondary}`.
- **Cartão “Formulários” no detalhe da equipe** — superfície `{colors.surface-raised}`, borda `{colors.border}`, raio `{rounded.md}`; título e contagem agrupados, ação primária alinhada ao conteúdo no desktop e em largura total no mobile.
- **Índice ativo** — fundo azul claro, texto `{colors.primary-deep}` e indicação adicional que não dependa apenas da cor.
- **Cabeçalho do editor** — título com estilo de heading; estado do rascunho em texto secundário; ações alinhadas à direita no desktop e empilhadas em telas estreitas.
- **Cartão de pergunta e seção** — fundo `{colors.surface-raised}`, borda `{colors.border}` e realce `{colors.primary}` na pergunta em edição; cantos `{rounded.md}`.
- **Campo de texto e seleção** — rótulo persistente acima do campo; fundo `{colors.surface-raised}`, borda `{colors.border}`, cantos `{rounded.md}` e foco visível.
- **Alternativas** — linhas de campo empilhadas com controle de remover ao lado; quadrado para múltipla escolha e círculo para escolha única.
- **Escala** — cinco valores igualmente espaçados; cada rótulo editável fica associado ao valor correspondente.
- **Imagem e resposta** — área de exemplo tracejada com legenda; estado não depende só de ícone ou cor.
- **Controles de ícone** — fundo neutro, contorno visível no foco e nome acessível; setas para ordenar, sinal de mais para adicionar e × para remover.
- **Avisos e estado** — `{colors.ink-primary}` sobre superfície clara; erro usa texto e mensagem explícitos, além da cor.
- **Prévia** — folha branca com título, descrição, seções e perguntas em fluxo vertical.
- **Diálogo de saída** — superfície branca central, texto direto e ações “Salvar”, “Descartar” e “Continuar editando” visualmente distintas.
- **Foco** — contorno visível `{colors.primary-deep}`; amarelo aparece como segundo sinal de foco, não como único contraste.

## Do's and Don'ts

| Do | Don't |
|---|---|
| Usar azul profundo em botões com texto branco | Usar `{colors.primary}` com texto branco pequeno (contraste medido 3.73:1) |
| Usar amarelo com texto escuro para destaque breve | Usar amarelo como fundo de texto longo |
| Reservar fundo branco para cartões sobre `{colors.surface-base}` | Copiar banner fotográfico ou composição de marketing do site |
| Preservar estrutura familiar de editor em cartões | Reproduzir logotipo ou identidade visual do Google Forms |
