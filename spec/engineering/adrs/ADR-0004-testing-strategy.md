# ADR-0004: testes por camada, com fakes, na JVM e no iOS

## Objetivo
Decide o que testar em cada camada, com que ferramentas e onde os testes rodam.

## Contexto
- O desafio pede testes unitários de filtro e agrupamento. O Plus pede testes de UI ou de integração.
- Um número errado no resumo tem impacto real. As regras precisam de casos de borda exatos.
- A mesma regra roda em Android e iOS.

## Decisão
- **Domínio:**
  - cobre o filtro, os intervalos de período, o agrupamento, o resumo, a missão do dia e a fase;
  - cada teste usa fixtures pequenas montadas no próprio teste e um relógio fixo.
- **Dados:** cobre o mapper e a conversão de dinheiro, a tolerância do contrato e o JSON ilegível.
- **ViewModel:**
  - cobre as transições Carregando → Com conteúdo, Carregando → Erro → nova tentativa → Com conteúdo e filtro → Sem resultado → "Limpar filtros" → Com conteúdo;
  - cobre também o olho, o compartilhamento e os eventos.
- **UI:** usa `runComposeUiTest` sobre os `Content` sem estado. Cobre os estados, os filtros, a missão, o detalhe e a semântica de acessibilidade.
- **Navegação (integração):** roda o `NavHost` real com ViewModels reais, montados pelas fixtures. A fonte, o compartilhamento, o analytics e os formatadores são fakes escritos à mão, e o relógio é fixo. Prova que o ViewModel fica preso à entrada da pilha e que a rota leva o `id` e o olho (CA-44, CA-50, RF-35). Ver o [system-design](../system-design.md), Testes.
- **Formatadores:** os mesmos casos pt-BR e en-US em `androidHostTest` e `iosTest`.
- **Ferramentas:**
  - os fakes são escritos à mão (fonte, repositório, `ShareLauncher`, `AnalyticsTracker` e formatadores), sem biblioteca de mock;
  - os nomes seguem `given … when … then …`;
  - cada teste cita no KDoc o `CA-xx` que prova.
- **Onde rodam:** os testes comuns rodam na JVM e no simulador iOS. Os testes de UI rodam no simulador iOS e no emulador Android.

## Alternativas
- **Bibliotecas de mock:** são rápidas de escrever, mas acoplam o teste à implementação.
- **Só testes de UI:** são lentos, e a regra fica sem caso de borda.
- **Snapshots e gate de cobertura:** dão segurança visual, mas são infraestrutura além do pedido.

## Consequências
- Os critérios de aceite viram testes com nome rastreável.
- O iOS é provado pelos mesmos testes comuns.
- Os testes de navegação dependem da API dos ViewModels e esperam o estado com `waitUntil`. Por isso, ficam poucos, só para o que apenas a integração prova.
- A configuração dos testes de UI comuns no Android é o maior risco de setup. O primeiro passo do [plan.md](../../delivery/plan.md) valida essa configuração.
