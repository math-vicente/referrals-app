# Foundation: Tela de Indicações dos Parceiros

## Objetivo
Define o problema, para quem é a tela, o escopo da entrega e a linguagem única da feature.

## Problema
O parceiro indica clientes e recebe comissão pelas indicações válidas. Para confiar no programa e continuar indicando, ele precisa responder a três perguntas, rápido e com números certos:
- quanto vou receber;
- em que status está cada indicação;
- o que posso fazer quando uma indicação não avança.

A Tela de Indicações dos Parceiros responde a essas perguntas num só lugar e convida o parceiro a indicar de novo.

## Para quem
O **parceiro** é um empreendedor ou revendedor que indica clientes entre uma tarefa e outra.
- Ele usa o celular com pouco tempo, às vezes em público.
- Quer uma resposta rápida e um número em que possa confiar.
- Pode usar fonte grande, leitor de tela ou o aparelho em outra região.

## Histórias
1. Quando abro a tela, quero ver quanto vou receber, para planejar meu caixa.
2. Quando procuro uma indicação, quero filtrar por status e por período, para achar o que importa.
3. Quando uma indicação não está válida, quero entender a fase dela e o que fazer, para não perder a comissão.
4. Quando ainda não indiquei hoje, ou nunca indiquei, quero compartilhar meu link com um toque, para indicar mais.
5. Quando estou em público, quero esconder os valores, para proteger minha privacidade.

## Escopo
- Uma lista de indicações agrupada por dia ([REQ-001](requirements/REQ-001-list-and-summary.md)).
- Um resumo do recorte: quantidade e valor total ([REQ-001](requirements/REQ-001-list-and-summary.md)).
- Um filtro por status e por período, com um atalho "Limpar filtros" ([REQ-002](requirements/REQ-002-filters.md)).
- Os estados Carregando, Erro, Sem indicações e Sem resultado ([REQ-003](requirements/REQ-003-screen-states.md)).
- O olho para ocultar valores ([REQ-001](requirements/REQ-001-list-and-summary.md)).
- A missão do dia e o convite da primeira indicação, que compartilham o link do parceiro ([REQ-001](requirements/REQ-001-list-and-summary.md), [REQ-003](requirements/REQ-003-screen-states.md)).
- O detalhe da indicação, com o texto da fase e a ação quando ela existe ([REQ-005](requirements/REQ-005-detail-and-actions.md)).
- Moeda e data pelo locale do aparelho, acessibilidade, e Android e iOS com as mesmas regras ([REQ-004](requirements/REQ-004-perceived-quality.md)).
- Os eventos de produto, impressos no console ([analytics.md](analytics.md)).

## Fora de escopo
- Criar, editar ou mover uma indicação.
- Back-end, autenticação e paginação.
- Pagamento da comissão e data de pagamento.
- Visualizações alternativas (quadro ou gráfico).
- Modo escuro.
- Outros idiomas além do pt-BR.
- Filtros por canal ou por forma de pagamento.
- Período personalizado.
- Envio de eventos a uma ferramenta real.
- Modo offline e cache local. Compartilhar o link já funciona sem rede (RN-22).

## Métrica de sucesso
A métrica norte é **indicações válidas por parceiro ativo no mês**. As métricas de apoio e os eventos estão no [analytics.md](analytics.md).

## Glossário
Esta é a linguagem obrigatória da spec e do código.

| Termo | Código | Definição | Não confundir com |
|---|---|---|---|
| Parceiro | — | quem indica clientes e recebe comissão | o cliente indicado |
| Indicação | `Referral` | um cliente indicado pelo parceiro, com valor e status | o cliente em si |
| Status | `ReferralStatus` | a situação atual da indicação: Válida, Pendente, Em análise, Estornada, Inválida ou Em atualização | fase |
| Fase | `ReferralGuidance` | o texto do detalhe: o que o status significa e o que o parceiro pode fazer | status |
| Filtro de status | `StatusFilter` | "Todos" ou um único status | — |
| Período | `PeriodFilter` | o intervalo de datas do filtro | data de pagamento |
| Filtro padrão | `ReferralFilters.Default` | status Todos e período Todo o período | — |
| Recorte | — | as indicações que passam nos dois filtros | todas as indicações |
| Resumo | `ReferralsSummary` | a quantidade e o valor total do status do resumo, no recorte | total geral |
| Valor total | `ReferralsSummary.total` | a soma do status do resumo, no recorte | soma de todos os status |
| Data local | — | `createdAt` convertido para o fuso do aparelho | o dia em UTC |
| Hoje | `ReferralCalendar.today()` | a data local do relógio injetado | — |
| Grupo do dia | `DayGroup` | as indicações de uma mesma data local, sob um cabeçalho | período |
| Canal | `ReferralChannel` | a origem da indicação: Link de indicação, Pronta entrega ou Ton na mão | link do parceiro |
| Forma de pagamento | `PaymentMethod` | como o cliente paga: Boleto ou Cartão | canal |
| Link do parceiro | `PartnerLink` | o endereço que o parceiro compartilha para indicar | o canal "Link de indicação" |
| Missão do dia | `isDailyMissionVisible` | o cartão que convida a compartilhar o link quando não há indicação hoje | o estado Sem indicações |
| Sem indicações | `ReferralsUiState.Content.Empty` | o arquivo não tem nenhuma indicação | Sem resultado |
| Sem resultado | `ReferralsUiState.Content.NoResults` | há indicações, mas o recorte está vazio | Sem indicações |
| Ocultar valores | `areValuesHidden` | troca todo valor em dinheiro por uma máscara | apagar dados |
| Cenário de debug | `DebugScenario` | uma combinação de fonte e relógio, só no build de debug | estado da tela |
