# ADR-0003: dinheiro em centavos, relógio e fuso injetados, formatação nativa

## Objetivo
Decide como representar o dinheiro, como calcular "hoje" e os períodos, e como formatar a moeda e a data por locale.

## Contexto
- O JSON traz o valor como decimal (`310.0`). Somar em ponto flutuante acumula erro.
- O JSON traz as datas em UTC. O layout agrupa por dia local: em UTC, o resumo do mês mudaria.
- Os dados de exemplo são de fev–mar/2026. Com o relógio real, "Mês atual" fica vazio.
- A formatação de moeda e data muda por locale (pt-BR "R$ 3.660,00", en-US "R$3,660.00").

## Decisão
- **Dinheiro:**
  - `Money(cents: Long)`, com a moeda sempre BRL;
  - o mapper converte o texto do número JSON para centavos, sem `Double`, com HALF_UP acima de 2 casas;
  - as somas são em `Long`.
- **Tempo:**
  - `kotlin.time.Instant` para a data da indicação e `LocalDate` para o dia;
  - `ReferralCalendar(clock, timeZone)` é injetado e é o único que conhece o relógio e o fuso;
  - `PeriodFilter.rangeFor(today)` devolve o intervalo `[início, fim)` em datas locais.
- **Formatação:**
  - as interfaces `MoneyFormatter` e `DateFormatter` ficam em `presentation`;
  - as implementações usam os formatadores do Android e do iOS, com o locale do aparelho.

## Alternativas
- **`Double` e texto de moeda montado à mão:** é impreciso e fica preso a um idioma.
- **Biblioteca de decimal:** é precisa, mas é uma dependência para somar inteiros.
- **Relógio e fuso chamados direto:** os testes deixam de ser determinísticos, e o debug não reproduz o layout.
- **Formatação comum em Kotlin:** exigiria tabelas próprias de locale.

## Consequências
- Os totais são exatos, e as bordas de dia e de mês são testáveis com um relógio fixo.
- O build de debug reproduz o layout com o relógio em 12/03/2026.
- Duas implementações nativas pequenas rodam os mesmos casos de teste nas duas plataformas.
- Dois parceiros em fusos diferentes podem ver a mesma indicação em dias diferentes. Isso é esperado.
