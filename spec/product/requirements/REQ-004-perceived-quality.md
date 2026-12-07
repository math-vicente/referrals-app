# REQ-004: qualidade percebida

## Objetivo
Define a formatação por locale, a acessibilidade e a paridade entre Android e iOS. A tela deve funcionar bem para quem usa fonte grande, leitor de tela ou o aparelho em outra região.

## Histórias
- Quando uso o aparelho em outra região, quero ver moeda e data no formato que conheço, para ler sem esforço.
- Quando uso leitor de tela, quero entender cada indicação num só foco, para navegar rápido.
- Quando uso fonte grande, quero ler todos os valores inteiros, para confiar no número.

## Requisitos funcionais
- **RF-19:** A moeda e a data seguem o locale do aparelho, pelos formatadores nativos de cada plataforma (RN-15).
- **RF-20:** Os textos da interface são só em pt-BR, em `composeResources/values/strings.xml`.
- **RF-21:** O item é lido como uma frase, num só foco: nome, status, valor, produto, canal e forma de pagamento.
- **RF-22:** O título da tela, cada cabeçalho de dia e o título de cada estado são headings. O cabeçalho é lido sem caixa alta.
- **RF-23:** Os chips dizem o filtro e a seleção ("Período, Todo o período"). O olho diz "Ocultar valores" ou "Mostrar valores". O funil diz "Filtros" e, com filtro ativo, "Filtros, com filtros ativos".
- **RF-24:** O resumo é uma live region educada: o leitor anuncia o novo resumo quando um filtro muda, sem mover o foco.
- **RF-25:** Com os valores ocultos, o leitor lê "valor oculto", e não os símbolos da máscara.
- **RF-26:** Todo alvo de toque tem pelo menos 48 × 48 dp. O texto tem contraste de pelo menos 4,5:1. Os ícones e as bordas dos controles têm contraste de pelo menos 3:1.
- **RF-27:** O status nunca depende só da cor: a tag sempre mostra o rótulo.
- **RF-28:** Com a fonte do sistema em 200%, nenhum texto fica cortado. O resumo empilha as duas colunas.
- **RF-29:** Android e iOS usam o mesmo código de regras e de tela, e mostram os mesmos grupos, quantidades e valores.

## Estados da tela e casos de borda
| Situação | Comportamento |
|---|---|
| aparelho em en-US | moeda "R$3,660.00", data "March 12, 2026"; os textos continuam em pt-BR |
| aparelho em outro fuso | os grupos e os períodos seguem o fuso do aparelho (RN-03) |
| leitor de tela no Carregando | anuncia "Carregando indicações" uma vez e não lê os blocos do skeleton |
| fonte 200% no item | o nome e o valor quebram linha; a tag e o valor nunca se sobrepõem |
| sistema pede menos movimento | nenhuma animação depende de movimento para fazer sentido |

## Fora de escopo
- Tradução para outros idiomas.
- Modo escuro.
- Direção de texto da direita para a esquerda.

## Critérios de aceite
- **CA-36:** Dado `Money(366000)` e o locale pt-BR, então o texto é "R$ 3.660,00". No locale en-US, é "R$3,660.00". O caso roda em Android e em iOS.
- **CA-37:** Dado a data 12/03/2026 e o locale pt-BR, então o cabeçalho é "12 de março de 2026". No locale en-US, é "March 12, 2026".
- **CA-38:** Dado o leitor de tela, quando o foco chega num item, então ele lê, num só foco, o nome, o status, o valor, o produto, o canal e a forma de pagamento.
- **CA-39:** Dado o leitor de tela, então o título da tela e cada cabeçalho de dia têm o papel de heading.
- **CA-40:** Dado os valores ocultos, quando o foco chega no valor total, então o leitor lê "valor oculto".
- **CA-41:** Dado qualquer status, então a tag mostra o rótulo em texto, além da cor.
- **CA-42:** Dado a fonte em 200%, então o valor total e o valor de cada item aparecem inteiros, e os alvos de toque têm pelo menos 48 dp.
- **CA-43:** Dado os mesmos dados, o mesmo relógio e o mesmo fuso, então Android e iOS mostram os mesmos grupos, quantidades e valores.
