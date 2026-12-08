# Tela de Indicações dos Parceiros

Tela mobile, em Android e iOS, onde o parceiro acompanha as indicações que fez e quanto vai receber por elas. Feita em **Kotlin Multiplatform + Compose Multiplatform**, com regras, estado e interface compartilhados. A fonte é o arquivo local [`statements.json`](shared/src/commonMain/composeResources/files/statements.json), tratado como a resposta de uma API.

A tela responde a três perguntas do parceiro: **quanto vou receber**, **em que status está cada indicação** e **o que posso fazer quando uma indicação não avança**.

## Como rodar
**Pré-requisitos:** JDK 21 (o do Android Studio serve), Android SDK e, para o iOS, Xcode num Mac com Apple Silicon.

| Ação | Comando |
|---|---|
| App Android (debug) | `./gradlew :androidApp:assembleDebug`, ou rodar `androidApp` no Android Studio |
| App iOS | abrir `iosApp/iosApp.xcodeproj` no Xcode e rodar no simulador |
| Todos os testes de unidade (JVM e simulador iOS) | `./gradlew :shared:allTests` |
| Testes na JVM | `./gradlew :shared:testAndroidHostTest` |
| Testes no simulador iOS (inclui os de UI) | `./gradlew :shared:iosSimulatorArm64Test` |
| Testes de UI no emulador Android | `./gradlew :shared:connectedAndroidDeviceTest` |

No build de **debug**, o app abre uma lista de cenários. No **release**, abre direto a tela, com o relógio real.

## Cenários de demonstração
Cada cenário troca só a fonte e o relógio no `AppContainer`. A feature não tem nenhum `if` de cenário. O fuso de todos é `America/Sao_Paulo`.

| Cenário | O que mostra | "Hoje" |
|---|---|---|
| Padrão | os dados do layout: **15 válidas · R$ 7.070,00**; em Mês atual, **4 · R$ 3.660,00** | 12/03/2026 |
| Sem indicação hoje | a missão do dia e o Sem resultado nos períodos recentes | 15/06/2026 |
| Primeira vez | Sem indicações, com o convite para compartilhar o link | 12/03/2026 |
| Erro e depois sucesso | Erro com "Tentar novamente" e "Compartilhar meu link"; a 2ª leitura funciona | 12/03/2026 |
| Carregamento lento | o skeleton por 2 s | 12/03/2026 |

O roteiro completo, com todos os números esperados, está em [verification.md](spec/delivery/verification.md).

## Arquitetura
Um módulo `shared` com o código em `commonMain`, e dois hosts finos: `androidApp` e `iosApp`. As camadas são pacotes, e a dependência aponta para o domínio.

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

| Camada | Tem | Nunca |
|---|---|---|
| `domain` | modelos puros, `Money`, filtros, `ReferralCalendar`, interfaces do repositório e do analytics, use cases | Compose, Android, iOS, serialização |
| `data` | DTO, mapper, fonte, repositório, analytics de console | `presentation`, `ui` |
| `presentation` | ViewModels com `StateFlow<UiState>`, interfaces dos formatadores e do compartilhamento | Composables, regra de negócio |
| `ui` | `Screen` (com estado) e `Content` (sem estado), componentes, tema, navegação | filtrar, somar, formatar, ler o relógio |

- **Estado:** um `StateFlow<ReferralsUiState>` por tela. Os filtros, o olho e a missão do dia ficam fora do selado `Content` (Carregando, Erro, Sem indicações, Sem resultado, Com conteúdo), para sobreviver às trocas de estado.
- **Navegação:** Navigation Compose multiplataforma, com 2 rotas tipadas. Voltar do detalhe mantém os filtros, o olho e a rolagem.
- **Plataforma:** os formatadores de moeda e data e o compartilhamento são nativos e entram por interface, sem `expect`/`actual`. Assim, os testes usam fakes.
- **Visibilidade:** `explicitApi()`. Tudo é `internal`, menos os pontos de entrada dos hosts.

Detalhes em [system-design.md](spec/engineering/system-design.md).

## Decisões técnicas
| Decisão | Por quê | ADR |
|---|---|---|
| Um módulo, com Clean Architecture por pacote e MVVM | separa as regras da tela sem custo de build; o ponto de divisão em módulos está descrito | [ADR-0001](spec/engineering/adrs/ADR-0001-architecture-layers.md) |
| `StateFlow` com conteúdo selado e funções diretas no ViewModel | com 6 ações, funções diretas são mais legíveis que um MVI | [ADR-0002](spec/engineering/adrs/ADR-0002-screen-state.md) |
| Dinheiro em centavos (`Long`), relógio e fuso injetados, formatação nativa | `310.0` em `Double` gera erro de soma; o dia da indicação depende do fuso, e o teste precisa de um "hoje" fixo | [ADR-0003](spec/engineering/adrs/ADR-0003-money-time-locale.md) |
| Testes por camada, com fakes escritos à mão, na JVM e no iOS | o mesmo `commonTest` prova as mesmas regras nas duas plataformas | [ADR-0004](spec/engineering/adrs/ADR-0004-testing-strategy.md) |
| DI manual (`AppContainer`) | com uma tela, um framework de DI não se paga | [system-design](spec/engineering/system-design.md) |

## Decisões de produto
- **Um só recorte:** o resumo e a lista saem do mesmo recorte, calculado uma vez por mudança de filtro. A tela nunca mostra um total incoerente com a lista.
- **O resumo segue o status:** em "Todos", mostra as Válidas, que é o que o parceiro vai receber. Com um status filtrado, mostra esse status.
- **Contrato tolerante:** um status novo vira "Em atualização", aparece na lista e fica fora de toda soma. Um item ruim é descartado e contado num evento, e nunca derruba a tela.
- **Missão do dia:** sem indicação hoje, um cartão convida a compartilhar o link.
- **Compartilhar sem depender de nada:** o link do parceiro também está no Erro e no Sem indicações, porque compartilhar não depende da rede nem da lista.
- **Ocultar valores:** o olho troca todo valor por uma máscara, para quem usa o app em público. O leitor de tela lê "valor oculto".
- **Ação real só onde existe:** no detalhe, só a indicação Pendente tem botão ("Reenviar link ao cliente"). Nenhum botão falso.
- **Eventos sem dado pessoal:** 4 eventos, cada um ligado a uma métrica. Nenhum leva nome, valor, link ou texto livre ([analytics.md](spec/product/analytics.md)).

## Suposições sobre os dados
- O `amount` está em reais, como número decimal. O app converte para centavos por conversão decimal exata.
- O `createdAt` está em UTC. O dia da indicação é a data no fuso do aparelho: por isso, a `ind_019`, de 01/03 à 01h30 UTC, cai em 28/02 em São Paulo, e Mês atual dá R$ 3.660,00, e não R$ 3.970,00.
- No debug, "hoje" é 12/03/2026, para reproduzir o layout. No release, o relógio é o real: com os dados de exemplo, os períodos recentes ficam vazios.
- O significado de cada status foi inferido dos dados e do layout ([business-rules.md](spec/product/business-rules.md), RN-01).
- O link do parceiro é fixo e fictício (`https://example.com/indique/parceiro-demo`).

## Testes
**120 testes na JVM, 180 no simulador iOS e 177 no emulador Android, todos verdes.** O simulador e o emulador rodam também os testes de UI e os oráculos sobre o arquivo real. Cada teste cita no KDoc o critério de aceite (`CA-xx`) que prova.

| Nível | O que prova |
|---|---|
| Domínio | filtros e intervalos de período (bordas com relógio e fuso fixos), agrupamento e ordenação, resumo, missão, fase |
| Dados | contrato do JSON, campos ruins, status novo, conversão para centavos, erro de JSON |
| Oráculos | os números do layout e do roteiro sobre o arquivo real, iguais nas duas plataformas |
| ViewModel | os 5 estados, filtros, "Limpar filtros", "Tentar novamente", olho, eventos |
| Formatadores nativos | moeda e data em pt-BR e en-US, no Android e no iOS |
| UI | estados, filtros, missão, detalhe e semântica de acessibilidade, com `runComposeUiTest` |
| Integração | navegação com ViewModels reais e a lista de cenários com o `AppContainer` real |

## Acessibilidade
- Cada item é lido num só foco: nome, status, valor, produto, canal e forma de pagamento.
- O título, os cabeçalhos de dia e os títulos dos estados são headings.
- Os chips dizem o filtro e a seleção. O resumo é uma live region: o novo total é anunciado quando o filtro muda.
- O status nunca depende só da cor. Os alvos de toque têm pelo menos 48 dp, e a fonte em 200% não corta valores.
- A moeda e a data seguem o locale do aparelho. Os textos da interface são só em pt-BR.
- Verificado à mão com TalkBack, VoiceOver, fonte em 200% e o aparelho em en-US, pelo roteiro do [verification.md](spec/delivery/verification.md).

## Spec driven development e uso de IA
O projeto foi construído a partir de uma spec, escrita antes do código e mantida como **a única fonte da verdade**. Comece por [spec/README.md](spec/README.md).

- **A spec:** o problema e o glossário, as regras (`RN-xx`), os requisitos e critérios de aceite (`RF-xx`, `CA-xx`), o design de cada tela, a arquitetura, as ADRs, o plano de entrega e o roteiro de verificação.
- **O fluxo:** a spec foi escrita com apoio de IA, e cada documento foi revisado por mim. No código, o agente segue o [AGENTS.md](AGENTS.md) e faz um passo do [plano](spec/delivery/plan.md) por vez: lê as regras do passo, escreve o código com os testes e roda tudo. Eu reviso cada diff antes do commit.
- **A regra:** num conflito entre o código e a spec, o agente para e pergunta. Se o comportamento muda, a spec muda primeiro.
- **A responsabilidade:** respondo por toda decisão e todo código entregue.

## Limitações
Fora do escopo desta entrega, por decisão: modo escuro, outros idiomas, quadro ou gráfico, filtros por canal ou forma de pagamento, período personalizado, back-end, cache entre sessões, envio real de eventos, snapshots e CI. Ver [foundation.md](spec/product/foundation.md), Fora de escopo.
