# REQ-002: filtros de status e período

## Objetivo
Define como o parceiro filtra as indicações e como o resumo e a lista seguem juntos o mesmo recorte.

## Histórias
- Quando procuro indicações de um status, quero filtrar por ele, para ver só o que importa agora.
- Quando quero conferir outro intervalo, quero filtrar por período, para comparar com o que lembro.
- Quando me perco nos filtros, quero limpar tudo com um toque, para voltar ao início.

## Requisitos funcionais
- **RF-07:** O chip de período abre uma folha inferior com as 6 opções da RN-05. A opção atual aparece selecionada.
- **RF-08:** O chip de status abre uma folha inferior com Todos e os 5 status da RN-04. A opção atual aparece selecionada.
- **RF-09:** O toque numa opção aplica o filtro e fecha a folha.
- **RF-10:** O chip de período mostra sempre o período escolhido. O chip de status mostra "Status" em Todos e o rótulo do status quando há um filtrado. Um chip fora do padrão tem destaque.
- **RF-11:** O botão de funil abre uma folha com os dois grupos de opções e o botão "Limpar filtros". O funil mostra um ponto quando algum filtro está ativo (RN-08).
- **RF-12:** "Limpar filtros" volta os dois filtros ao padrão (RN-08).
- **RF-13:** Cada mudança de filtro recalcula o recorte uma vez, e o resumo e a lista mudam juntos (RN-11).

## Regras de negócio
As regras são a RN-03 (data local), a RN-04 a RN-08 (filtros, intervalos e recorte) e a RN-11 (um só recorte), na [business-rules.md](../business-rules.md).

## Estados da tela e casos de borda
| Situação | Comportamento |
|---|---|
| uma indicação foi criada em 01/03 às 01:30 UTC, no fuso de São Paulo | ela é de 28/02 e entra no Mês anterior, não no Mês atual |
| hoje é o último dia do mês | Mês atual vai até o fim desse dia; Mês anterior é o mês de antes |
| hoje é 1º de janeiro | Mês anterior é dezembro do ano anterior |
| Últimos N dias | inclui hoje e os N − 1 dias anteriores |
| o recorte fica vazio | a tela mostra Sem resultado ([REQ-003](REQ-003-screen-states.md)) |
| o filtro de status está em Todos | indicações "Em atualização" aparecem; em qualquer outro status, não |

## Fora de escopo
- Seleção múltipla de status.
- Período personalizado.
- Filtro por canal ou forma de pagamento.
- Quantidade ao lado de cada opção.
- Guardar os filtros entre aberturas do app.

## Critérios de aceite
- **CA-15:** Dado a primeira abertura, então o status é Todos, o período é Todo o período e o funil não tem ponto.
- **CA-16:** Dado que o parceiro escolhe o status Pendente, então a lista tem só indicações Pendentes, o resumo mostra "Indicações pendentes" e o chip mostra "Pendente" com destaque.
- **CA-17:** Dado o status Pendente, quando o parceiro escolhe Mês atual, então a lista tem só Pendentes do mês atual, e o status continua Pendente.
- **CA-18:** Dado hoje = 12/03/2026 e o fuso `America/Sao_Paulo`, então Mês atual é [01/03/2026, 01/04/2026) e Mês anterior é [01/02/2026, 01/03/2026).
- **CA-19:** Dado o fuso `America/Sao_Paulo` e uma indicação em `2026-03-01T01:30:17Z`, então ela entra no Mês anterior e fica fora do Mês atual.
- **CA-20:** Dado hoje = 12/03/2026, então Últimos 30 dias é [11/02/2026, 13/03/2026), Últimos 90 dias é [13/12/2025, 13/03/2026) e Últimos 180 dias é [14/09/2025, 13/03/2026).
- **CA-21:** Dado hoje = 01/01/2027, então Mês anterior é [01/12/2026, 01/01/2027).
- **CA-22:** Dado o período Mês anterior, quando o parceiro escolhe o status Válida, então o período continua Mês anterior.
- **CA-23:** Dado um filtro ativo, então o funil mostra um ponto. Quando o parceiro toca em "Limpar filtros", então os filtros voltam ao padrão e o ponto some.
- **CA-24:** Dado qualquer combinação de filtros, então a quantidade do resumo é igual ao número de itens da lista com o status do resumo.
