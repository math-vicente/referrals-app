# System design: Tela de Indicações dos Parceiros

## Objetivo
Define como o código se organiza: as pastas, as camadas, o estado da tela, a montagem de dependências, a navegação, os cenários de debug, as bibliotecas, os testes e os comandos.

## Visão geral
```mermaid
flowchart LR
    J[statements.json] --> DS[ReferralsDataSource]
    DS --> R[ReferralsRepositoryImpl]
    R --> UC[Use cases do domínio]
    UC --> VM[ViewModels]
    VM --> S[StateFlow de UiState]
    S --> UI[Composables]
    UI -- funções do ViewModel --> VM
```

O fluxo é unidirecional. A UI lê o estado e chama funções do ViewModel. O ViewModel chama os use cases. O domínio não conhece nenhuma camada acima dele.

## Estrutura de pastas
```
shared/
└── src/
    ├── commonMain/kotlin/<pacote>/
    │   ├── data/           DTO, mapper, fonte, ReferralsRepositoryImpl, ConsoleAnalyticsTracker
    │   ├── domain/         modelos, ReferralsRepository, AnalyticsTracker, ReferralCalendar, use cases
    │   ├── presentation/   ViewModels, UiState, formatadores (interfaces), ShareLauncher e ShareMessages (interfaces)
    │   ├── ui/             telas, componentes, tema e tokens, navegação
    │   │   └── debug/      a lista de cenários e a navegação de debug (só no debug)
    │   ├── debug/          DebugScenario, o relógio fixo e os decoradores da fonte
    │   └── di/             AppContainer
    ├── commonMain/composeResources/   files/statements.json, values/strings.xml, drawable/
    ├── androidMain/        formatadores e ShareLauncher
    ├── iosMain/            formatadores, ShareLauncher e MainViewController
    └── commonTest/         testes unitários, de ViewModel e de UI, fakes e fixtures
androidApp/                 host fino Android, com a MainActivity
iosApp/                     projeto Xcode, host fino em Swift
gradle/libs.versions.toml   todas as versões
```

## Camadas
| Camada | Tem | Pode depender de | Nunca |
|---|---|---|---|
| `domain` | modelos puros, `Money`, enums, filtros, `ReferralCalendar`, interfaces `ReferralsRepository` e `AnalyticsTracker`, use cases | só da stdlib, `kotlinx-datetime` e `kotlinx-coroutines-core` | Compose, Android, iOS, serialização |
| `data` | `ReferralDto`, `ReferralMapper`, `ReferralsDataSource` e a implementação de recurso, `ReferralsRepositoryImpl`, `ConsoleAnalyticsTracker` | `domain`, serialização, recursos do Compose | `presentation`, `ui` |
| `presentation` | `ReferralsViewModel`, `ReferralDetailViewModel`, `UiState`, `MoneyFormatter`, `DateFormatter`, `ShareLauncher` | `domain` | Composables, `data` concreto |
| `ui` | telas `Screen` (stateful) e `Content` (stateless), componentes, tema, `NavHost` | `presentation` | regra de negócio, formatação, relógio |

- **Visibilidade:** o `shared` usa `explicitApi()`. Tudo é `internal`, menos os pontos de entrada dos hosts: `App`, `DebugApp`, `androidAppContainer`, `MainViewController` e os tipos das suas assinaturas (`AppContainer` e `DebugScenario`, com construtor e membros `internal`). Assim, o framework iOS exporta só o que o Swift chama.

## Domínio
- **`ReferralCalendar(clock, timeZone)`** fornece `today()`, `localDate(instant)` e `localDateTime(instant)`. É o único lugar que conhece o relógio e o fuso (RN-03).
- **Use cases:** classes com `operator fun invoke`.

| Use case | Entrada → saída | Regras |
|---|---|---|
| `GetReferralsUseCase` | — → `ReferralsLoad` (lança `ReferralsUnavailableException`) | contrato |
| `FilterReferralsUseCase` | indicações + `ReferralFilters` → recorte | RN-04 a RN-07 |
| `GroupReferralsByDayUseCase` | recorte → `List<DayGroup>` | RN-12, RN-13 |
| `CalculateReferralsSummaryUseCase` | recorte + `StatusFilter` → `ReferralsSummary` | RN-09, RN-10 |
| `HasReferralTodayUseCase` | indicações → `Boolean` | RN-17 |
| `GetReferralByIdUseCase` | `id` → `Referral?` | — |

- `PeriodFilter.rangeFor(today)` é a função pura do intervalo (RN-06).
- `StatusFilter.Options` é a lista das opções do filtro de status, na ordem da RN-04 e sem `UNKNOWN` (RN-02). A folha de status usa essa lista.
- `ReferralGuidance.of(status)` é a função pura da fase (RN-18, RN-19).

## Estado da tela (ADR-0002)
```kotlin
data class ReferralsUiState(
    val filters: ReferralFilters = ReferralFilters.Default,
    val areValuesHidden: Boolean = false,
    val isDailyMissionVisible: Boolean = false,
    val content: Content = Content.Loading,
) {
    sealed interface Content {
        data object Loading : Content
        data object Error : Content
        data object Empty : Content
        data object NoResults : Content
        data class Loaded(val summary: SummaryUi, val groups: List<DayGroupUi>) : Content
    }
}
```

- O selado `Content` fica aninhado em `ReferralsUiState`, para não ter o mesmo nome do Composable `ReferralsContent`.

- **`ReferralsViewModel`:**
  - expõe `val state: StateFlow<ReferralsUiState>`;
  - tem as funções `retry()`, `selectStatus(StatusFilter)`, `selectPeriod(PeriodFilter)`, `clearFilters()`, `toggleValuesVisibility()` e `shareLink(SharePlacement)`.
- **Uma lista em memória:** o ViewModel guarda a lista carregada. Cada mudança de filtro chama `FilterReferralsUseCase` uma vez, e o recorte alimenta o resumo e os grupos (RN-11).
- **Textos prontos:** os modelos `SummaryUi`, `DayGroupUi` e `ReferralItemUi` levam o dinheiro e a data já formatados. Os rótulos fixos (status, canal, períodos) vêm de `strings.xml` na UI, por enum.
- **`ReferralDetailViewModel(id, valuesHidden)`:** expõe `StateFlow<ReferralDetailUiState>` (`Loading`, `NotFound`, `Loaded`) e a função `resendLink()`. Ele registra `referral_detail_opened` uma vez, quando chega em `Loaded`.
- **Compartilhamento:** o ViewModel escolhe a mensagem, pede o texto à interface `ShareMessages` e chama `ShareLauncher.share(text)`. Ele também registra `referral_link_shared`. Não há canal de efeitos.
  - Os textos das mensagens ficam no `strings.xml`. A implementação `ResourceShareMessages`, no pacote `ui`, lê esses textos pelo Compose Resources. O `presentation` só conhece a interface.
  - O primeiro nome da mensagem ao cliente segue a [UI-002](../design/UI-002-referral-detail.md).
- **Ocultar valores:** os modelos levam sempre o texto formatado, e o estado leva `areValuesHidden`. A máscara e a leitura "valor oculto" são do componente `MoneyText`, na UI.
- **Folha de filtro aberta:** é estado só de UI. A `ReferralsScreen` guarda qual folha está aberta (`rememberSaveable`) e passa esse valor ao `ReferralsContent`, que não guarda estado próprio.
- **Sem rede:** o compartilhamento usa só o `PartnerLink` do `AppContainer` e a folha do sistema. `shareLink(SharePlacement.ERROR_STATE)` funciona mesmo sem nenhuma indicação carregada (RN-22).

## Montagem de dependências
- `AppContainer` cria tudo à mão: a fonte, o parser, o repositório, o `ReferralCalendar`, os use cases, os formatadores, o `ShareLauncher`, o `AnalyticsTracker` e o `PartnerLink`.
- Os ViewModels são criados com `viewModel { }` do Lifecycle multiplataforma, a partir do container.
- O release usa `Clock.System` e `TimeZone.currentSystemDefault()`. Nenhum outro lugar chama o relógio do sistema.
- A leitura do arquivo roda no `Dispatchers.IO`, padrão do `ResourceReferralsDataSource`. O `ReferralsRepositoryImpl` recebe o `parseDispatcher`, que decodifica e mapeia o JSON fora da thread principal. O padrão do `AppContainer` é `Dispatchers.Default`; os testes passam `Dispatchers.Unconfined`, na mesma thread, e o tempo virtual continua valendo.
- O `AppContainer` fica em `commonMain` e recebe do host os formatadores, o `ShareLauncher` e a `AnalyticsPlatform`. Cada plataforma tem uma função de fábrica, sem `expect`/`actual`:
  - `androidAppContainer(context)`, em `androidMain`, passa o `applicationContext` ao `AndroidShareLauncher` e usa `AnalyticsPlatform.ANDROID`;
  - `iosAppContainer()`, em `iosMain`, usa `AnalyticsPlatform.IOS`.
- A fonte, o relógio e o fuso são parâmetros do `AppContainer`. Os padrões são o arquivo real, o relógio do sistema e o fuso do sistema, e são o que o release usa. Com o relógio real, "Mês atual" fica vazio com os dados de exemplo. Os cenários de debug trocam a fonte e o relógio por esses mesmos parâmetros.
- Cada fábrica tem uma sobrecarga com o cenário: `androidAppContainer(context, scenario)` e `iosAppContainer(scenario)`. Ela monta o container com a fonte, o relógio e o fuso do cenário. As fábricas sem cenário servem ao release.

## Navegação
- O app usa Navigation Compose multiplataforma, com 2 rotas tipadas (`@Serializable`):
  - `ReferralsRoute`;
  - `ReferralDetailRoute(id: String, valuesHidden: Boolean)`.
- A lista fica na pilha enquanto o detalhe está aberto. Por isso, voltar mantém os filtros, o olho e a rolagem.
- O `ReferralsNavHost`, no pacote `ui/navigation`, recebe uma fábrica de ViewModel para cada rota e não conhece o `AppContainer`. O `App` liga as fábricas ao container.
- Cada ViewModel é criado com `viewModel { }` dentro da sua rota e fica preso à entrada da pilha:
  - o da lista sobrevive enquanto o detalhe está aberto;
  - cada abertura do detalhe cria um `ReferralDetailViewModel` novo, limpo quando o detalhe sai da pilha;
  - quando a entrada da lista sai da pilha, o ViewModel dela é limpo, e a próxima entrada abre com os valores visíveis (RN-16).
- A `ReferralsScreen` expõe `onItemClick(id, valuesHidden)`, com o olho do seu estado. O `ReferralsContent` só conhece o `id`.
- A posição de rolagem é um `LazyListState` guardado pela `ReferralsScreen`, salvo com a entrada da pilha, e passado ao `ReferralsContent`.
- **Voltar:** a seta e "Voltar para a lista" voltam à lista na pilha. O botão e o gesto de voltar do Android, e o gesto da borda do iOS, são tratados pelo próprio `NavHost`. As transições são as padrão da biblioteca.
- **Seta da lista:** o `ReferralsNavHost` recebe `onBack` opcional e o repassa à `ReferralsScreen`. No release, ele vem nulo, e a lista é a raiz, sem seta.
- **Debug:** a navegação de debug, em `ui/debug`, envolve a feature com um `NavHost` próprio e as rotas `DebugScenariosRoute` e `DebugScenarioRoute(scenarioName)`. As 2 rotas da feature não mudam. Ver Cenários de debug.

## Plataforma
| Interface | Android (`androidMain`) | iOS (`iosMain`) |
|---|---|---|
| `MoneyFormatter` | `NumberFormat.getCurrencyInstance(Locale.getDefault())` com a moeda BRL | `NSNumberFormatter` em estilo moeda, com `currencyCode = "BRL"` e o locale atual |
| `DateFormatter` | `DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)` e `SHORT`, e `ofLocalizedTime(FormatStyle.SHORT)` | `NSDateFormatter` com `dateStyle` longo e curto, e `timeStyle` curto |
| `ShareLauncher` | `Intent.ACTION_SEND` com chooser | `UIActivityViewController` |

- O `DateFormatter` tem 3 funções: `formatLongDate(LocalDate)`, para o cabeçalho do dia, e `formatShortDate(LocalDate)` e `formatShortTime(LocalTime)`, para o detalhe. Ele recebe a data e a hora já locais, vindas do `ReferralCalendar`, e não converte fuso. A UI monta "Hoje, {data}" e "{data} às {hora}" com os textos do `strings.xml`.
- Os formatadores leem o locale do aparelho a cada chamada, por um provedor injetável. Os testes injetam pt-BR e en-US.
- O valor chega ao formatador nativo sem ponto flutuante: `BigDecimal` no Android e `NSDecimalNumber` no iOS.
- No iOS, o locale atual junta o idioma do app com a região do aparelho. O `Info.plist` declara `CFBundleLocalizations` com `pt-BR` e `en`. Assim, o aparelho em pt-BR dá `pt_BR`, e em en-US dá `en_US`. Os textos continuam só em pt-BR (RF-20).

As capacidades nativas entram por interface, e não por `expect`/`actual`. Assim, o `commonTest` usa fakes.

## Cenários de debug
- `enum class DebugScenario` fica no pacote `debug`. Cada cenário define a fonte e o relógio. O fuso de todos é `America/Sao_Paulo`.

| Cenário | Fonte | Relógio |
|---|---|---|
| Padrão | arquivo real | 12/03/2026 12:00 |
| Sem indicação hoje | arquivo real | 15/06/2026 12:00 |
| Primeira vez | lista vazia | 12/03/2026 12:00 |
| Erro e depois sucesso | falha na 1ª leitura | 12/03/2026 12:00 |
| Carregamento lento | atraso de 2 s | 12/03/2026 12:00 |

- As fontes de cenário são pequenas, em `debug/`, e a feature não tem nenhum `if` de cenário:
  - **lista vazia:** `EmptyReferralsDataSource` devolve `[]` e não lê o arquivo;
  - **falha na 1ª leitura:** `FailOnceReferralsDataSource` decora o arquivo real. A 1ª leitura de cada instância falha, e as outras leem o arquivo;
  - **atraso de 2 s:** `DelayedReferralsDataSource` decora o arquivo real. Toda leitura espera 2 s com `delay` de coroutine, testável com tempo virtual.
- O relógio fixo de cada cenário fica em `debug/`, sem depender do relógio de teste.
- O host informa se é debug. O Android usa a flag de app depurável (`ApplicationInfo.FLAG_DEBUGGABLE`), e o iOS usa `#if DEBUG` no Swift e chama `MainViewController(isDebug)`.
  - No debug, o app abre a lista de cenários (`DebugApp`, em `ui/debug`), e a seta voltar da Tela de Indicações dos Parceiros retorna a ela. O voltar do sistema também retorna.
  - No release, o app abre direto a Tela de Indicações dos Parceiros (`App`), sem seta.
- **Um container por entrada:** cada entrada num cenário cria um `AppContainer` novo, com a fonte, o repositório e o relógio do cenário. Ele fica num `ViewModel` preso à entrada de `DebugScenarioRoute`, que é o dono do `NavHost` da feature.
  - Voltar à lista de cenários limpa o container e os ViewModels da lista e do detalhe.
  - Entrar de novo abre com os valores visíveis (RN-16) e repete o cenário do início: no Erro e depois sucesso, a 1ª leitura falha de novo.
- O código de debug entra no binário de release, porque o `shared` é uma biblioteca só. Ele não é alcançável: só o host de debug chama `DebugApp`.
- Os textos e a acessibilidade da lista de cenários ficam na [UI-001](../design/UI-001-referrals.md), Lista de cenários.

## Bibliotecas
As versões ficam só em `gradle/libs.versions.toml`. O Android exige no mínimo a API 26, porque o `kotlinx-datetime` e o `DateTimeFormatter` usam `java.time`, sem desugaring.
- Kotlin Multiplatform e Compose Multiplatform, com Compose Resources.
- `kotlinx-serialization-json`, `kotlinx-datetime` e `kotlinx-coroutines`.
- `lifecycle-viewmodel-compose` (AndroidX) e `navigation-compose` (JetBrains), multiplataforma.
- Testes: `kotlin-test`, `kotlinx-coroutines-test` e `compose.uiTest`, com `ui-test-manifest` no Android.

## Testes (ADR-0004)
| Nível | O que prova | Onde roda |
|---|---|---|
| Domínio | filtro, intervalos, agrupamento, resumo, missão, fase | `commonTest`: JVM e simulador iOS |
| Dados | mapper, conversão de dinheiro, tolerância do contrato, erro de JSON | `commonTest` |
| Oráculos (arquivo real) | os números do [verification.md](../delivery/verification.md), cenário Padrão, sobre o `statements.json` real: o mesmo resultado nas duas plataformas (CA-43) | `commonTest`: simulador iOS e emulador Android; fora da JVM, porque `Res.readBytes` só acha o recurso no dispositivo |
| ViewModel | estados, filtros, olho, compartilhamento e eventos, com fakes e relógio fixo | `commonTest` |
| Formatadores | pt-BR e en-US, com os mesmos casos | `androidHostTest` e `iosTest` |
| UI | estados, filtros, missão, detalhe e semântica, sobre os `Content` sem estado | `commonTest` com `runComposeUiTest`: simulador iOS e emulador Android |
| Navegação (integração) | abrir o detalhe e voltar com os filtros, o olho e a rolagem (CA-44, CA-50, RF-35), sobre o `ReferralsNavHost` | `commonTest` com `runComposeUiTest`: simulador iOS e emulador Android |
| Cenários de debug | cada cenário define a fonte, o relógio e o fuso, e abre no estado certo, com ViewModel real e tempo virtual | `commonTest`: JVM e simulador iOS |
| Cenários de debug (integração) | a lista de cenários, a seta voltar e um container novo por entrada (CA-10), sobre o `DebugApp` com o `AppContainer` real e fontes falsas | `commonTest` com `runComposeUiTest`: simulador iOS e emulador Android |

- **Por que integração:** os testes de navegação usam ViewModels reais, montados pelas fixtures de `commonTest` com fakes, use cases reais e relógio fixo, sem o `AppContainer`. O risco desses CA é o escopo do ViewModel na entrada da pilha. Um estado montado à mão fora do `NavHost` não provaria esse escopo.

## Comandos
| Ação | Comando |
|---|---|
| Build Android de debug | `./gradlew :androidApp:assembleDebug` |
| Todos os testes de unidade (JVM e iOS) | `./gradlew :shared:allTests` |
| Testes na JVM do Android | `./gradlew :shared:testAndroidHostTest` |
| Testes no simulador iOS | `./gradlew :shared:iosSimulatorArm64Test` |
| Testes de UI no emulador Android | `./gradlew :shared:connectedAndroidDeviceTest` |
| App iOS | abrir `iosApp/iosApp.xcodeproj` no Xcode e rodar |

## ADRs
| ADR | Decisão |
|---|---|
| [ADR-0001](adrs/ADR-0001-architecture-layers.md) | um módulo compartilhado, com Clean Architecture e MVVM |
| [ADR-0002](adrs/ADR-0002-screen-state.md) | `StateFlow` com conteúdo selado e funções diretas |
| [ADR-0003](adrs/ADR-0003-money-time-locale.md) | dinheiro em centavos, relógio e fuso injetados, formatação nativa |
| [ADR-0004](adrs/ADR-0004-testing-strategy.md) | testes por camada, com fakes, na JVM e no iOS |
