# ADR-0002: `StateFlow` com conteúdo selado e funções diretas

## Objetivo
Decide como o ViewModel expõe o estado da tela e recebe as interações do parceiro.

## Contexto
- A tela tem 5 estados: Carregando, Erro, Sem indicações, Sem resultado e Com conteúdo.
- Os filtros continuam visíveis no Sem resultado. O olho vale em todos os estados com conteúdo.
- Estados impossíveis, como carregando e com erro ao mesmo tempo, não podem existir.

## Decisão
- Cada tela tem um único estado imutável, exposto como `StateFlow<UiState>`.
- O conteúdo é uma `sealed interface`: `Loading`, `Error`, `Empty`, `NoResults` ou `Loaded`. A UI usa um `when` exaustivo.
- Os filtros, o olho e a missão do dia ficam fora do selado, para sobreviver às trocas de conteúdo.
- Cada interação é uma função direta e nomeada: `selectStatus()`, `selectPeriod()`, `clearFilters()`, `toggleValuesVisibility()`, `retry()` e `shareLink()`.
- O compartilhamento é chamado pelo ViewModel, por `ShareLauncher`. Não há canal de efeitos.
- Cada tela tem um `Screen` (coleta o estado, liga o ViewModel) e um `Content(state, callbacks)` sem estado próprio. O `Content` é o alvo dos previews e dos testes de UI.

## Alternativas
- **Vários booleanos (`isLoading`, `isError`):** permitem combinações inválidas.
- **Entrada única `onAction(Action)` com efeitos one-shot:** dá estrutura de MVI, mas adiciona tipos sem ganho para uma tela.
- **Biblioteca de MVI:** é uma dependência a mais para o mesmo resultado.

## Consequências
- Os estados inválidos não existem, e cada transição tem um teste de ViewModel.
- A API do ViewModel se lê como a lista de interações da tela.
- O ViewModel depende de `ShareLauncher`, que no teste é um fake.
