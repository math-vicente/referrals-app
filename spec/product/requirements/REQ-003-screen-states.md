# REQ-003: estados da tela

## Objetivo
Define os estados Carregando, Erro, Sem indicações e Sem resultado, e como a tela tolera dados ruins. O parceiro nunca fica sem saída.

## Histórias
- Quando a tela demora, quero ver que algo está carregando, para não achar que travou.
- Quando algo falha, quero tentar de novo, para não precisar sair do app.
- Quando entro pela primeira vez, quero saber como começar, para fazer minha primeira indicação.
- Quando um filtro não traz nada, quero voltar ao início com um toque, para não ficar perdido.

## Requisitos funcionais
- **RF-14:** Carregando mostra os filtros desabilitados e um skeleton do resumo e de 3 itens. Nada se move quando o conteúdo chega.
- **RF-15:** Erro mostra um ícone, um título, um texto e o botão "Tentar novamente", que volta para Carregando e relê o arquivo. Um botão secundário, "Compartilhar meu link", deixa o parceiro indicar mesmo sem conseguir ver o histórico (RN-22).
- **RF-16:** Sem indicações mostra uma ilustração, um título e um texto que incentivam a primeira indicação, e o botão "Compartilhar meu link" (RN-20). Sem filtros e sem resumo.
- **RF-17:** Sem resultado mantém os filtros e a missão do dia (se ela estiver visível), e mostra uma mensagem com os filtros ativos e o botão "Limpar filtros".
- **RF-18:** Um dado desconhecido ou inválido nunca quebra a tela nem as somas ([data-source.md](../data-source.md)).

## Estados da tela e casos de borda
| Situação | Comportamento |
|---|---|
| a leitura demora | o skeleton fica na tela; o leitor de tela anuncia "Carregando indicações" uma vez |
| a leitura falha | Erro; "Tentar novamente" relê o arquivo |
| o parceiro está sem sinal | compartilhar o link funciona em qualquer estado com o botão, inclusive no Erro (RN-22) |
| a nova tentativa também falha | Erro de novo, com "Tentar novamente" disponível |
| o JSON está ilegível | Erro, nunca Sem indicações |
| o arquivo é `[]` | Sem indicações |
| todos os itens são descartados pelo contrato | Sem indicações |
| há indicações, mas o recorte está vazio | Sem resultado |
| "Limpar filtros" no Sem resultado | volta ao padrão; como o arquivo tem indicações, a lista aparece |
| um item tem status novo | ele aparece como "Em atualização" só em Todos, fora do resumo |
| um item não tem `amount` ou `createdAt` válido | o item some, e os outros aparecem normalmente |

## Fora de escopo
- Modo offline e cache entre sessões.
- Nova tentativa automática.
- Mensagens de erro por tipo de falha.

## Critérios de aceite
- **CA-25:** Dado uma fonte lenta, quando a tela abre, então aparecem o skeleton e os filtros desabilitados. Quando o conteúdo chega, então o resumo e a lista ocupam o lugar do skeleton.
- **CA-26:** Dado uma fonte que falha uma vez, quando a tela abre, então aparece o Erro. Quando o parceiro toca em "Tentar novamente", então aparece o conteúdo.
- **CA-27:** Dado uma fonte que falha sempre, quando o parceiro toca em "Tentar novamente", então o Erro volta, com o botão disponível.
- **CA-28:** Dado um JSON ilegível, então a tela mostra Erro, e não Sem indicações.
- **CA-29:** Dado o Erro, quando o parceiro toca em "Compartilhar meu link", então o compartilhamento nativo abre com o link do parceiro.
- **CA-30:** Dado o arquivo `[]`, então a tela mostra Sem indicações, com o botão "Compartilhar meu link", sem filtros e sem resumo.
- **CA-31:** Dado Sem indicações, quando o parceiro toca em "Compartilhar meu link", então o compartilhamento nativo abre com o link do parceiro.
- **CA-32:** Dado indicações só de março e o período Mês atual com hoje em junho, então a tela mostra Sem resultado, com os filtros visíveis e o botão "Limpar filtros".
- **CA-33:** Dado Sem resultado, quando o parceiro toca em "Limpar filtros", então os filtros voltam ao padrão e a lista aparece.
- **CA-34:** Dado um item com status `CHARGEBACK`, então ele aparece como "Em atualização" com o filtro em Todos, some com qualquer status filtrado e não muda o resumo.
- **CA-35:** Dado um item sem `amount` e outro com `createdAt` inválido, então os dois somem, e os outros itens aparecem.
