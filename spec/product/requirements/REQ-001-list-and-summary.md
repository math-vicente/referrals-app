# REQ-001: lista, resumo e missão do dia

## Objetivo
Define o que o parceiro vê no estado Com conteúdo: o resumo, a missão do dia, a lista agrupada por dia e o olho de ocultar valores.

## Histórias
- Quando abro a tela, quero ver quanto vou receber no recorte, para planejar meu caixa.
- Quando olho a lista, quero ver as indicações por dia, para acompanhar o que aconteceu.
- Quando estou em público, quero esconder os valores, para proteger minha privacidade.
- Quando ainda não indiquei hoje, quero um convite para compartilhar meu link, para manter meu ritmo.

## Requisitos funcionais
- **RF-01:** A lista agrupa as indicações do recorte por dia, na ordem da RN-12. Cada grupo tem um cabeçalho com a data por extenso, e o grupo de hoje começa com "Hoje" (RN-13).
- **RF-02:** O item mostra o ícone da forma de pagamento, o nome, o produto, o canal, o valor, a tag de status e a seta.
- **RF-03:** O resumo mostra a quantidade e o valor total do status do resumo, no recorte (RN-09 a RN-11).
- **RF-04:** O olho oculta e mostra todos os valores em dinheiro (RN-16).
- **RF-05:** A missão do dia aparece abaixo do resumo, fora da lista, quando não há indicação hoje (RN-17). O botão "Compartilhar meu link" abre o compartilhamento (RN-20).
- **RF-06:** O toque no item abre o detalhe da indicação ([REQ-005](REQ-005-detail-and-actions.md)).

## Estados da tela e casos de borda
| Situação | Comportamento |
|---|---|
| uma indicação foi criada de madrugada em UTC | ela fica no grupo da data local, que pode ser o dia anterior ao dia em UTC |
| duas indicações têm o mesmo `createdAt` | o `id` em ordem crescente decide a ordem |
| o arquivo chega fora de ordem | a tela mostra a mesma ordem de um arquivo ordenado |
| o recorte tem uma indicação "Em atualização" | ela aparece na lista com a tag neutra e fica fora do resumo |
| uma indicação não tem produto | a linha do produto some, e o item mantém o mesmo alinhamento |
| há indicação hoje, mas o filtro a esconde | a missão do dia continua oculta, porque olha o arquivo inteiro |
| os valores estão ocultos e o parceiro troca de filtro | os valores continuam ocultos |

## Fora de escopo
- O total geral de todos os status.
- A previsão de pagamento.
- Os rótulos "Ontem" e "Esta semana".
- Dispensar a missão do dia.

## Critérios de aceite
- **CA-01:** Dado indicações em 3 dias diferentes, quando a lista aparece, então há 3 grupos, do dia mais recente ao mais antigo.
- **CA-02:** Dado o fuso `America/Sao_Paulo` e uma indicação em `2026-03-12T01:40:00Z`, então ela fica no grupo de 11 de março de 2026.
- **CA-03:** Dado o mesmo conjunto de indicações em ordem aleatória, então os grupos e os itens aparecem na mesma ordem do conjunto ordenado.
- **CA-04:** Dado duas indicações no mesmo instante, então a de `id` menor aparece primeiro.
- **CA-05:** Dado uma indicação com a data local de hoje, então o cabeçalho do grupo dela começa com "Hoje".
- **CA-06:** Dado o filtro de status em Todos, então o resumo mostra "Indicações válidas" e soma só as indicações Válidas do recorte.
- **CA-07:** Dado o status Pendente filtrado, então o resumo mostra "Indicações pendentes" e soma só as Pendentes do recorte.
- **CA-08:** Dado uma indicação "Em atualização" no recorte, então ela não muda a quantidade nem o valor total do resumo.
- **CA-09:** Dado que o parceiro toca no olho, então todo valor do resumo e da lista vira "R$ ••••", e as quantidades continuam iguais.
- **CA-10:** Dado os valores ocultos, quando o parceiro troca o período, então os valores continuam ocultos. Quando ele sai da tela e volta, então os valores aparecem.
- **CA-11:** Dado que nenhuma indicação tem a data local de hoje, então a missão do dia aparece abaixo do resumo.
- **CA-12:** Dado uma indicação de hoje e o período Mês anterior, então a missão do dia continua oculta.
- **CA-13:** Dado a missão do dia visível, quando o parceiro toca em "Compartilhar meu link", então o compartilhamento nativo abre com o link do parceiro.
- **CA-14:** Dado uma indicação Válida com boleto, então o item mostra o ícone de boleto, o nome, o produto, o canal, o valor e a tag "Válida".
