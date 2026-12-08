# UI-002: detalhe da indicação

## Objetivo
Define a anatomia, os estados, os textos pt-BR e a acessibilidade do detalhe da indicação, aberto pela seta do item da lista. Os tokens, o tom e os componentes comuns (`StatusTag`, `MoneyText`) estão na [UI-001](UI-001-referrals.md).

## Anatomia
```
┌──────────────────────────────────────────────┐
│ ←            {nome do cliente}               │ barra: seta voltar + nome
│ [Pendente]                      {valor}      │ StatusTag + MoneyText
│ Produto              {produto}               │ DetailRow (some sem produto)
│ Canal                {canal}                 │ DetailRow
│ Forma de pagamento   {forma de pagamento}    │ DetailRow
│ Data da indicação    {data} às {hora}        │ DetailRow, locale e fuso do aparelho
│ ┌──────────────────────────────────────────┐ │
│ │ O que eu preciso fazer?                  │ │ PhaseCard
│ │ {texto da fase do status (RN-18)}        │ │
│ └──────────────────────────────────────────┘ │
│ [ Reenviar link ao cliente ]                 │ só Pendente (RN-19)
└──────────────────────────────────────────────┘
```

- A tela é rolável. O botão fica logo abaixo do bloco da fase, e não fixo no rodapé, para não cobrir o conteúdo com fonte grande.
- O valor respeita o olho da lista: com os valores ocultos, aparece "R$ ••••".
- A linha da tag e do valor não tem rótulo. As 4 `DetailRow` têm rótulo.
- Sem nome, a barra mostra "Nome não informado", como a lista.

## Estados
| Estado | O que aparece | Ação |
|---|---|---|
| Carregando | barra só com a seta, sem nome; skeleton estático da tag, do valor e de 4 linhas | voltar |
| Não encontrado | barra só com a seta, sem nome; o ícone de alerta do Erro da lista, o título e o botão, centralizados | voltar; Voltar para a lista (o mesmo destino da seta) |
| Com conteúdo | a anatomia acima | voltar; Reenviar link ao cliente (só Pendente) |

## Textos (pt-BR)
| Chave | Texto |
|---|---|
| linhas | Produto · Canal · Forma de pagamento · Data da indicação (o status e o valor não têm rótulo: são a tag e o valor) |
| data e hora | {data curta} às {hora curta}, pelo locale (pt-BR: "12/03/2026 às 11:42"; en-US: "3/12/26 às 11:42 AM", porque os textos são só pt-BR) |
| bloco da fase | O que eu preciso fazer? · os textos da RN-18, um por status |
| ação | Reenviar link ao cliente |
| mensagem ao cliente | Oi, {primeiro nome}! Segue o link para concluir sua contratação: {link} · sem nome: Oi! Segue o link para concluir sua contratação: {link} |
| não encontrado | Não encontramos esta indicação. · Voltar para a lista |
| carregando (leitor de tela) | Carregando indicação |

O **primeiro nome** é o nome sem os espaços das pontas, até o primeiro espaço ("Gabrielle V" → "Gabrielle"). Sem nome, vale a variante sem nome.

Os rótulos de status, canal, forma de pagamento, nome ausente e valor oculto são os da UI-001.

## Componentes
| Componente | Entradas | Acessibilidade |
|---|---|---|
| `ReferralDetailTopBar` | nome do cliente (opcional), `onBack` | nome como heading; seta lida como "Voltar"; sem nome, só a seta |
| `DetailRow` | rótulo, valor | um só foco por linha: "{rótulo}, {valor}" |
| `PhaseCard` | texto da fase | título "O que eu preciso fazer?" como heading; o texto é lido em seguida |
| `StatusTag` · `MoneyText` | ver UI-001 | ver UI-001 |
| `StateMessage` | ícone, título, botão | ver UI-001 |
| `DetailLoadingSkeleton` | — | anuncia "Carregando indicação" uma vez, em live region educada; os blocos não são lidos |

## Acessibilidade
- **Ordem de leitura:** nome → status e valor → linhas → fase → botão.
- **Status e valor:** são lidos juntos: "{status}, {valor}". Com o olho ativo, o valor é lido como "valor oculto".
- **Botão:** tem foco próprio e alvo de pelo menos 48 dp, com o rótulo "Reenviar link ao cliente".
- **Fonte 200%:** o rótulo e o valor de cada linha empilham quando não cabem lado a lado. Nada fica cortado.

## Fora de escopo
- Histórico de status da indicação.
- Editar, cancelar ou contestar a indicação.
- Contato com o suporte.
