# AGENTS.md

## Objetivo
Guia para agentes de IA e pessoas que trabalham neste repositório. O projeto é a Tela de Indicações dos Parceiros, de um app mobile, em Kotlin Multiplatform com Compose Multiplatform, para Android e iOS.

## Fonte da verdade
A `spec/` é a spec da feature e a única fonte da verdade. Comece por `spec/README.md`. Os dados de exemplo ficam em `shared/src/commonMain/composeResources/files/statements.json`.

Num conflito entre o código e a `spec/`, pare e pergunte. Não invente regra.

## Onde está cada assunto
| Preciso de… | Leia |
|---|---|
| regras de status, filtro, período, resumo, dinheiro e missão (`RN-xx`) | `spec/product/business-rules.md` |
| contrato do JSON e modelo de domínio | `spec/product/data-source.md` |
| requisitos (`RF-xx`) e critérios de aceite (`CA-xx`) | `spec/product/requirements/` |
| eventos e privacidade | `spec/product/analytics.md` |
| lista: layout, componentes, textos, tokens e acessibilidade | `spec/design/UI-001-referrals.md` |
| detalhe: layout, textos e acessibilidade | `spec/design/UI-002-referral-detail.md` |
| pastas, camadas, estado, navegação e comandos | `spec/engineering/system-design.md` |
| por que a arquitetura é assim | `spec/engineering/adrs/` |
| ordem dos passos e definição de pronto | `spec/delivery/plan.md` |
| números esperados no app | `spec/delivery/verification.md` |

## Arquitetura
Um módulo `shared`, com o código em `commonMain`, e os hosts `androidApp` e `iosApp`. As camadas são pacotes, e a dependência aponta para o domínio.

| Camada | Responsabilidade | Proibido |
|---|---|---|
| `domain` | modelos puros, `Money(cents: Long)`, enums com `UNKNOWN`, filtros, `ReferralCalendar`, interfaces `ReferralsRepository` e `AnalyticsTracker`, use cases | importar Compose, Android, iOS, serialização, `data` ou `presentation` |
| `data` | `ReferralDto`, `ReferralMapper`, `ReferralsDataSource`, `ReferralsRepositoryImpl`, `ConsoleAnalyticsTracker` | importar `presentation` ou `ui` |
| `presentation` | ViewModels com `StateFlow<UiState>` e funções diretas; interfaces `MoneyFormatter`, `DateFormatter` e `ShareLauncher` | Composables; regra de negócio |
| `ui` | `Screen` (stateful), `Content` (stateless), componentes, tema, navegação | filtrar, agrupar, somar ou formatar; chamar o relógio |

Também existem os pacotes `di` (`AppContainer`, montagem manual) e `debug` (`DebugScenario`). As implementações nativas ficam em `androidMain` e `iosMain`.

## Regras invioláveis
- O resumo e a lista saem do mesmo recorte, calculado uma vez por mudança de filtro (RN-11).
- O dinheiro é sempre `Money` em centavos. Nunca use `Double` para valor.
- "Hoje", o dia e o período vêm só de `ReferralCalendar`. Nenhum código fora do `AppContainer` chama `Clock.System` ou o fuso do sistema.
- A moeda e a data são formatadas só pelos formatadores nativos injetados.
- Os textos da UI ficam em `composeResources/values/strings.xml`, só em pt-BR.
- Os eventos nunca levam nome, valor em dinheiro, link ou texto livre.
- A feature nunca testa o cenário de debug com `if`. Os cenários trocam só a fonte e o relógio no `AppContainer`.
- Nada de bibliotecas novas sem passar pela spec: nem DI, nem mock, nem MVI, nem gráficos.
- Tudo é `internal` (`explicitApi()`). Só os pontos de entrada dos hosts são `public` (system-design, Camadas).
- Todo dispatcher explícito é parâmetro de construtor, com o padrão do release (`Dispatchers.IO` na leitura, `Dispatchers.Default` no parse). Os testes passam o seu.

## Como trabalhar
1. Faça um passo do `spec/delivery/plan.md` por vez.
2. Antes de codar, leia os `RN`, `RF` e `CA` do passo.
3. Escreva o teste junto com o código. O nome segue `given … when … then …`, e o KDoc cita o `CA-xx`.
4. Rode os testes e confira que o app compila no Android e no iOS.
5. Se o comportamento mudar, atualize primeiro o arquivo dono na `spec/`.
6. Não faça commit sem a revisão de uma pessoa.

## Comandos
| Ação | Comando |
|---|---|
| Build Android de debug | `./gradlew :androidApp:assembleDebug` |
| Todos os testes de unidade (JVM e iOS) | `./gradlew :shared:allTests` |
| Testes na JVM do Android | `./gradlew :shared:testAndroidHostTest` |
| Testes no simulador iOS | `./gradlew :shared:iosSimulatorArm64Test` |
| Testes de UI no emulador Android | `./gradlew :shared:connectedAndroidDeviceTest` |
| App iOS | abrir `iosApp/iosApp.xcodeproj` no Xcode e rodar |

## Testes
- Os fakes são escritos à mão, em `commonTest`. Não use biblioteca de mock.
- Os testes de domínio e de ViewModel usam um relógio fixo e o fuso `America/Sao_Paulo`.
- Os testes de UI usam `runComposeUiTest` sobre os `Content`, sem ViewModel real.
- Os números dos dados reais ficam no `verification.md`. Só o `StatementsOraclesTest` os repete, para o CA-43. Nos outros testes, prefira fixtures pequenas montadas no próprio teste.

## Fora de escopo
Não implemente:
- quadro, gráfico, modo escuro, outros idiomas;
- quantidade nas opções de filtro, filtros extras ou período personalizado;
- back-end, cache entre sessões ou envio real de eventos;
- snapshots, gate de cobertura ou CI.

## Uso de IA
- A spec foi escrita para orientar o desenvolvimento com agentes de IA, sendo gerado os artefatos por IA e revisado/ testado por uma pessoa.
- O agente segue este arquivo, faz um passo por vez e não decide escopo.
