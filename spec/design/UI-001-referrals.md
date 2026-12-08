# UI-001: lista da Tela de Indicações dos Parceiros

## Objetivo
Define a anatomia, os estados, os textos pt-BR, os tokens e os componentes da lista de indicações, e a lista de cenários do debug. Este arquivo é o dono dos tokens e dos componentes comuns (`StatusTag`, `MoneyText`). O detalhe está na [UI-002](UI-002-referral-detail.md).

## Anatomia
A tela vai de cima para baixo. A área branca tem a barra, os filtros, o resumo e a missão. A área cinza tem a lista.

```
┌──────────────────────────────────────────────┐
│ ←            Indicações                      │ barra: seta voltar (só com destino) + título
│ [📅 Todo o período ▾] [Status ▾]  [⛛•] [👁]  │ filtros: período, status, funil (ponto se ativo), olho
│ ┌──────────────────────────────────────────┐ │
│ │ Indicações válidas │ Valor total          │ │ resumo (RN-09, RN-10)
│ │ {quantidade}       │ {valor total}        │ │ valor em verde e negrito
│ └──────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────┐ │
│ │ 🎯 Missão do dia                          │ │ só sem indicação hoje (RN-17)
│ │ Você ainda não indicou ninguém hoje…      │ │
│ │ [ Compartilhar meu link ]                 │ │
│ └──────────────────────────────────────────┘ │
│░HOJE, 12 DE MARÇO DE 2026░░░░░░░░░░░░░░░░░░░░│ cabeçalho do dia, caixa alta só visual
│ ┌──────────────────────────────────────────┐ │
│ │ ▥ Gabrielle V              R$ 310,00   › │ │ ícone de pagamento, nome, valor, seta
│ │   T3 Ton Max               [Válida]      │ │ produto, tag de status
│ │   Link de indicação                      │ │ canal; nome, produto e canal com o mesmo espaço (`space.xs`); a tag fica `space.sm` abaixo do valor
│ └──────────────────────────────────────────┘ │
└──────────────────────────────────────────────┘
```

- **Seta voltar:** aparece só quando o host fornece um destino. No build de debug, ela volta à lista de cenários. No release, a tela é a raiz, e a seta não aparece.
- **Funil:** abre a folha "Filtros" com os grupos Período e Status e o botão "Limpar filtros". O ponto aparece quando há filtro ativo (RN-08).
- **Folhas de filtro:** são folhas inferiores. O chip de período abre só o grupo Período, e o chip de status abre só o grupo Status. O toque numa opção aplica o filtro e fecha a folha.

## Estados
| Estado | O que aparece | Ação |
|---|---|---|
| Carregando | barra; filtros desabilitados; skeleton estático do resumo e de 3 itens, no mesmo tamanho e posição do conteúdo | — |
| Erro | ícone, título, texto, botão principal e botão secundário, centralizados | Tentar novamente · Compartilhar meu link (secundário, RN-22) |
| Sem indicações | ilustração simples, título, texto e botão; sem filtros e sem resumo | Compartilhar meu link |
| Sem resultado | filtros ativos, missão do dia (se visível), título, texto com os filtros e botão | Limpar filtros |
| Com conteúdo | filtros, resumo, missão do dia (se visível) e lista | filtros, olho, funil, item, missão |

## Textos (pt-BR)
| Chave | Texto |
|---|---|
| título | Indicações |
| períodos | Todo o período · Mês atual · Mês anterior · Últimos 30 dias · Últimos 90 dias · Últimos 180 dias |
| status | Todos · Válida · Pendente · Em análise · Estornada · Inválida · Em atualização |
| chip de status | Status (em Todos) · o rótulo do status filtrado |
| folhas | Período · Status · Filtros |
| resumo: quantidade | Indicações válidas · Indicações pendentes · Indicações em análise · Indicações estornadas · Indicações inválidas · Indicações em atualização (nunca aparece, porque o resumo nunca tem esse status; existe só para o mapeamento por enum ser completo) |
| resumo: valor | Valor total |
| cabeçalho de hoje | Hoje, {data por extenso} |
| canal | Link de indicação · Pronta entrega · Ton na mão · Outro canal |
| forma de pagamento (leitor de tela) | Boleto · Cartão · Forma de pagamento não informada |
| nome ausente | Nome não informado |
| valor oculto | R$ •••• (leitor de tela: valor oculto) |
| missão do dia | Missão do dia · Você ainda não indicou ninguém hoje. Compartilhe seu link e comece o dia somando comissão. |
| Sem indicações | Sua primeira indicação começa aqui · Compartilhe seu link com um cliente. Quando ele contratar, você acompanha tudo por aqui e vê quanto vai receber. |
| botão de compartilhar | Compartilhar meu link |
| Sem resultado | Nenhuma indicação encontrada · só com período: "Não há indicações {período na frase}." · com status: "Não há indicações com status {status} {período na frase}." O status usa o rótulo do chip ("Pendente") |
| período na frase | em todo o período · no mês atual · no mês anterior · nos últimos 30 dias · nos últimos 90 dias · nos últimos 180 dias |
| Erro | Não foi possível carregar suas indicações · Tente novamente em instantes. |
| botões | Tentar novamente · Limpar filtros |
| carregando (leitor de tela) | Carregando indicações |
| mensagem: missão, Sem indicações e Erro | Conheça e contrate pelo meu link: {link} |

Os textos de status, canal, forma de pagamento e valor oculto valem também para o detalhe.

**Tom:** segunda pessoa, frases curtas, botões com verbo. Nenhum texto lido pelo leitor de tela fica em caixa alta. O tom vale para as duas telas.

## Tokens
Os valores ficam no código, só em tema claro, tirados do layout de referência. Os tokens valem para as duas telas.

| Token | Uso |
|---|---|
| `color.accent` · `color.accentContainer` | chip ativo, valor total, botões principais |
| `color.surface` · `color.background` | área branca (barra, filtros, resumo) · área cinza (lista) |
| `color.onSurface` · `color.onSurfaceVariant` | texto principal · texto secundário (produto, canal, rótulos) |
| `color.status.valid` · `pending` · `review` · `negative` · `unknown` | fundo e texto de cada tag: verde, cinza, laranja, vermelho (Estornada e Inválida), neutro |
| `color.skeleton` | blocos do Carregando |
| `space.xs` a `space.xl` · `radius.card` · `radius.chip` | espaçamento e cantos |
| `size.touchMin` = 48 dp | alvo mínimo |
| `type.title` · `type.amount` · `type.body` · `type.caption` · `type.header` · `type.tag` | tipografia; `type.tag` (12 sp, seminegrito) é o rótulo da tag no item da lista |

## Componentes
| Componente | Entradas | Acessibilidade |
|---|---|---|
| `ReferralsTopBar` | título, `onBack?` | título como heading |
| `FilterBar` | filtros, filtro ativo, valores ocultos, habilitado | rótulo com a seleção; alvos de 48 dp |
| `FilterSheet` | grupos a mostrar, filtros atuais | opções com o estado selecionado |
| `SummaryCard` | rótulo da quantidade, quantidade, valor total, oculto | live region educada; valor oculto lido como "valor oculto"; um traço vertical fino separa as duas colunas, e some quando elas empilham |
| `DailyMissionCard` | ao tocar em compartilhar | título como heading; botão com foco próprio |
| `DayHeader` | data formatada, é hoje | recuo esquerdo `space.xl`; heading, lido sem caixa alta: o componente põe o texto em caixa alta só no desenho, e a semântica leva o texto original |
| `ReferralItem` | dados do item formatados, oculto, ao tocar | um só foco, lido como frase, com a ação "ver detalhes" |
| `StatusTag` | status, estilo do texto (opcional) | o rótulo sempre visível; comum às duas telas; no item da lista usa `type.tag`, e no detalhe o padrão `type.caption` |
| `MoneyText` | valor formatado, oculto | lê "valor oculto" quando mascarado; comum às duas telas |
| `StateMessage` | ilustração ou ícone, título, texto, botão principal, botão secundário opcional | título como heading; live region |
| `LoadingSkeleton` | — | anuncia "Carregando indicações" uma vez; os blocos não são lidos |

## Acessibilidade
- **Ordem de leitura:** título → filtros → resumo → missão → lista.
- **Item:** um só foco, lido como frase: "{nome}, {status}, {valor}, {produto}, {canal}, {forma de pagamento}". A ação de toque é "ver detalhes".
- **Filtros:** "Período, {seleção}" · "Status, {seleção}" · "Filtros" ou "Filtros, com filtros ativos" · "Ocultar valores" ou "Mostrar valores".
- **Contraste:** texto ≥ 4,5:1; ícones, bordas e tags ≥ 3:1 com o fundo.
- **Fonte 200%:** os textos quebram linha e nunca são cortados. O resumo empilha as duas colunas. No item, o valor e a tag descem para baixo do nome quando não cabem.
- **Movimento:** o skeleton é estático. Nenhuma informação depende de animação.

## Lista de cenários (só no debug)
É a primeira tela do build de debug. Ela escolhe o cenário com que a Tela de Indicações dos Parceiros abre. Os cenários estão no [system-design](../engineering/system-design.md), Cenários de debug. A lista não existe no release.

```
┌──────────────────────────────────────────────┐
│             Cenários de debug                │ barra: título, sem seta (a lista é a raiz)
│ Escolha um cenário para abrir a Tela de…     │ abertura
│ ┌──────────────────────────────────────────┐ │
│ │ Padrão                                 › │ │ nome
│ │ Arquivo real. Hoje é 12/03/2026.         │ │ descrição
│ └──────────────────────────────────────────┘ │
│ … um cartão por cenário, na ordem da tabela  │
└──────────────────────────────────────────────┘
```

| Chave | Texto |
|---|---|
| título | Cenários de debug |
| abertura | Escolha um cenário para abrir a Tela de Indicações dos Parceiros. O fuso é o de São Paulo. |
| Padrão | Padrão · Arquivo real. Hoje é 12/03/2026. |
| Sem indicação hoje | Sem indicação hoje · Arquivo real. Hoje é 15/06/2026. |
| Primeira vez | Primeira vez · Nenhuma indicação. Hoje é 12/03/2026. |
| Erro e depois sucesso | Erro e depois sucesso · A primeira leitura falha. Tentar novamente carrega a lista. Hoje é 12/03/2026. |
| Carregamento lento | Carregamento lento · A leitura demora 2 segundos. Hoje é 12/03/2026. |
| linha (leitor de tela) | {nome}. {descrição} |

- A data da descrição é texto fixo e não passa pelo formatador. Ela repete o relógio do cenário.
- Usa os mesmos tokens e a `ReferralsTopBar`, sem seta. Não há componente comum novo.
- **Acessibilidade:**
  - o título é heading;
  - cada linha é um só foco, lido como "{nome}. {descrição}", com papel de botão e alvo de pelo menos 48 dp;
  - a ordem de leitura é título → abertura → linhas;
  - com a fonte em 200%, os textos quebram linha, nunca são cortados, e a lista rola.

## Fora de escopo
- Modo escuro.
- Animações próprias.
- Tablet e orientação paisagem otimizados (a tela funciona, sem layout dedicado).
