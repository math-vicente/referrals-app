# Regras de negócio: Tela de Indicações dos Parceiros

## Objetivo
Define, de forma exata, cada status, filtro, período, agrupamento, soma e estado da tela. Este é o dono das regras `RN-xx`. O domínio e os testes seguem este arquivo.

## Status
- **RN-01: os status.** O arquivo traz 5 status conhecidos:

| Código | Rótulo | Significado |
|---|---|---|
| `VALID` | Válida | a comissão está confirmada |
| `PENDING` | Pendente | o cliente ainda precisa concluir uma etapa: pagar o boleto ou concluir a compra |
| `IN_REVIEW` | Em análise | a empresa está verificando a indicação |
| `REVERSED` | Estornada | a indicação foi válida, mas a venda foi desfeita |
| `INVALID` | Inválida | a indicação não atendeu aos critérios do programa |

- **RN-02: status desconhecido.** Um status fora da RN-01 vira `UNKNOWN`, com o rótulo "Em atualização".
  - Ele aparece na lista só com o filtro de status em Todos.
  - Ele não é opção do filtro.
  - Ele nunca entra numa soma.

## Tempo
- **RN-03: a data local.** A data local de uma indicação é o `createdAt` convertido para o fuso do aparelho. **Hoje** é a data local do relógio injetado, no mesmo fuso. Todo o cálculo de dia e de período usa só datas locais.

## Filtros e recorte
- **RN-04: o filtro de status.** As opções são Todos (padrão), Válida, Pendente, Em análise, Estornada e Inválida. A seleção é única.
- **RN-05: o filtro de período.** As opções são Todo o período (padrão), Mês atual, Mês anterior, Últimos 30 dias, Últimos 90 dias e Últimos 180 dias.
- **RN-06: os intervalos.** Cada intervalo usa datas locais. O início entra no intervalo, e o fim fica fora.

| Período | Intervalo `[início, fim)` |
|---|---|
| Todo o período | sem limite |
| Mês atual | do 1º dia do mês de hoje ao 1º dia do mês seguinte |
| Mês anterior | do 1º dia do mês anterior ao 1º dia do mês de hoje |
| Últimos N dias (N = 30, 90, 180) | de hoje − (N − 1) dias até amanhã: são N dias, contando hoje |

- **RN-07: o recorte.** O recorte tem as indicações que passam no filtro de status **e** no filtro de período. Mudar um filtro não muda o outro.
- **RN-08: o filtro padrão e "Limpar filtros".**
  - O filtro padrão é Todos com Todo o período.
  - Um filtro está **ativo** quando difere do padrão.
  - "Limpar filtros" volta os dois filtros ao padrão.

## Resumo
- **RN-09: o status do resumo.** Com o filtro em Todos, o status do resumo é `VALID`. Com um status filtrado, é esse status.
- **RN-10: o resumo.** O resumo tem a quantidade e o **valor total** das indicações do recorte que têm o status do resumo. O rótulo da quantidade segue esse status: "Indicações válidas", "Indicações pendentes" e assim por diante.
- **RN-11: um só recorte.** O resumo e a lista saem sempre do mesmo recorte, calculado uma única vez por mudança de filtro.

## Lista
- **RN-12: os grupos do dia.** As indicações do recorte se agrupam pela data local.
  - Os grupos vão do dia mais recente ao mais antigo.
  - Dentro do grupo, o `createdAt` mais recente vem primeiro.
  - Num empate, o `id` em ordem crescente decide.
  - A ordem do arquivo nunca importa.
- **RN-13: hoje.** O grupo cuja data local é hoje é marcado como "Hoje". Não existe "Ontem".

## Dinheiro
- **RN-14: centavos.** O valor chega em reais, como número decimal (`310.0`).
  - O valor é convertido para centavos inteiros por conversão decimal exata, sem ponto flutuante.
  - Com mais de 2 casas decimais, o arredondamento é HALF_UP na conversão.
  - As somas são feitas em centavos e nunca arredondam.
- **RN-15: a moeda.** A moeda é sempre o real (BRL). O formato segue o locale do aparelho.

## Ocultar valores
- **RN-16: o olho.**
  - Ocultar valores troca todo valor em dinheiro do resumo, da lista e do detalhe por uma máscara. As quantidades continuam visíveis.
  - A tela abre com os valores visíveis.
  - A escolha vale até o parceiro sair da Tela de Indicações dos Parceiros. Abrir o detalhe e voltar não é sair.
  - Os filtros não mudam a escolha.

## Missão do dia
- **RN-17: quando aparece.** A missão do dia aparece quando o arquivo tem pelo menos uma indicação e nenhuma delas tem a data local de hoje.
  - A regra olha todas as indicações, não o recorte. Os filtros não mudam a missão.
  - A missão não aparece nos estados Carregando, Erro e Sem indicações.

## Fase e ação
- **RN-18: a fase.** O detalhe explica a fase pelo status:

| Status | Fase | Ação |
|---|---|---|
| Válida | Sua comissão está confirmada e você não precisa fazer mais nada. | — |
| Pendente | O cliente ainda não finalizou a compra, então reenvie o link para ele concluir. | Reenviar link ao cliente |
| Em análise | Estamos conferindo esta indicação, e você só precisa aguardar. | — |
| Estornada | A venda foi cancelada e, por isso, a comissão também foi cancelada. | — |
| Inválida | Esta indicação não cumpriu as regras do programa e não vai gerar comissão. | — |
| Em atualização | O status desta indicação está sendo atualizado, então volte mais tarde. | — |

- **RN-19: só uma ação real.** Só o status Pendente tem ação. Nenhum outro status mostra botão.

## Compartilhamento
- **RN-20: o link do parceiro.** Todo compartilhamento abre a folha nativa com o link do parceiro.
  - O compartilhamento acontece em 4 lugares: a missão do dia, o estado Sem indicações, o estado Erro e a ação do detalhe.
  - Nesta entrega, o link é fixo e fictício (`https://example.com/indique/parceiro-demo`). Ele vem da montagem de dependências.
  - A mensagem nunca leva valor em dinheiro.

## Estados da tela
- **RN-21: o estado de cada situação.**

| Situação | Estado |
|---|---|
| a leitura do arquivo está em curso | Carregando |
| o arquivo não pôde ser lido, ou o JSON é ilegível | Erro |
| o arquivo foi lido e não sobrou nenhuma indicação depois do contrato | Sem indicações |
| há indicações, mas o recorte está vazio | Sem resultado |
| o recorte tem indicações | Com conteúdo |

Uma lista vazia nunca é Erro. Um item ruim nunca é Erro: a [data-source.md](data-source.md) define o que acontece com ele.

## Compartilhamento sem rede
- **RN-22: compartilhar nunca depende de nada.** Compartilhar o link nunca depende da rede nem da leitura das indicações.
  - O link vem da configuração local, e a folha de compartilhamento é do sistema. O app de destino envia a mensagem quando houver sinal.
  - Por isso, o estado Erro também oferece "Compartilhar meu link", como ação secundária. O parceiro na rua, sem sinal, consegue indicar.
