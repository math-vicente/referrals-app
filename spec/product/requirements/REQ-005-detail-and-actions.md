# REQ-005: detalhe e ações

## Objetivo
Define o detalhe da indicação, aberto pela seta do item. O detalhe mostra os dados da indicação, explica a fase dela e oferece a única ação real: reenviar o link quando ela está Pendente. A interface está na [UI-002](../../design/UI-002-referral-detail.md).

## Histórias
- Quando uma indicação não está válida, quero entender por quê, para saber se devo agir.
- Quando o cliente ainda não concluiu a compra, quero reenviar meu link com um toque, para não perder a comissão.

## Requisitos funcionais
- **RF-30:** O toque no item abre o detalhe. A barra tem a seta voltar e o nome do cliente.
- **RF-31:** O detalhe mostra o status (tag), o valor, o produto, o canal, a forma de pagamento e a data e a hora da indicação, pelo locale e pelo fuso do aparelho.
- **RF-32:** O bloco "O que eu preciso fazer?" mostra o texto da fase do status (RN-18). A forma de pagamento não muda o texto.
- **RF-33:** Só no status Pendente, o detalhe mostra o botão "Reenviar link ao cliente", que abre o compartilhamento com o link do parceiro (RN-19, RN-20).
- **RF-34:** O detalhe respeita o olho da lista. Com os valores ocultos, o valor aparece mascarado.
- **RF-35:** Voltar retorna à lista com os mesmos filtros, os mesmos valores ocultos ou visíveis e a mesma posição de rolagem.

## Estados da tela e casos de borda
| Situação | Comportamento |
|---|---|
| a indicação não está mais na lista carregada | o detalhe mostra "Não encontramos esta indicação." e o botão "Voltar para a lista" |
| a lista não estava carregada, e a nova leitura falha | Não encontrado, como acima |
| a indicação não tem produto | a linha Produto some |
| o canal ou a forma de pagamento é desconhecido | o detalhe mostra "Outro canal" ou "Forma de pagamento não informada" |
| o status é "Em atualização" | o texto da fase pede para voltar mais tarde, sem botão |
| o compartilhamento nativo é cancelado | o detalhe continua igual, sem mensagem de erro |

## Fora de escopo
- O histórico de status da indicação.
- Editar ou cancelar a indicação.
- Contato com o suporte.
- Ações para outros status além do Pendente.

## Critérios de aceite
- **CA-44:** Dado a lista, quando o parceiro toca numa indicação, então o detalhe abre com o nome dela na barra.
- **CA-45:** Dado uma indicação Válida, então o detalhe mostra "Sua comissão está confirmada e você não precisa fazer mais nada." e nenhum botão.
- **CA-46:** Dado uma indicação Pendente, com boleto ou com cartão, então o detalhe mostra "O cliente ainda não finalizou a compra, então reenvie o link para ele concluir." e o botão "Reenviar link ao cliente".
- **CA-47:** Dado uma indicação Em análise, Estornada, Inválida ou Em atualização, então o detalhe mostra o texto da fase e nenhum botão.
- **CA-48:** Dado uma indicação Pendente, quando o parceiro toca em "Reenviar link ao cliente", então o compartilhamento nativo abre com o link do parceiro, e a mensagem não tem valor em dinheiro.
- **CA-49:** Dado os valores ocultos na lista, quando o parceiro abre o detalhe, então o valor aparece como "R$ ••••".
- **CA-50:** Dado um filtro ativo, quando o parceiro abre o detalhe e volta, então a lista mostra os mesmos filtros.
- **CA-51:** Dado um `id` que não existe, então o detalhe mostra "Não encontramos esta indicação." e o botão "Voltar para a lista".
