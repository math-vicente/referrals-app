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

# Evidências em vídeo

Estes vídeos mostram a **Tela de Indicações dos Parceiros** funcionando no Android e no iOS. Nessa tela, o parceiro acompanha os clientes que indicou: quantas indicações foram aprovadas, quanto ele vai receber e em que pé está cada uma.

**Como ler os vídeos**
- Todo vídeo começa na tela **Cenários de debug**, que só existe na versão de teste. Cada cenário abre a mesma tela com outra situação: com dados, sem dados, com erro ou com carregamento lento. O cenário escolhe os dados e qual é o dia de "hoje", para os números saírem sempre iguais.
- No cenário **Padrão**, "hoje" é **12/03/2026** e a lista tem 40 indicações de exemplo.
- Os números esperados vêm do roteiro de verificação do projeto (`spec/delivery/verification.md`).
- No Android, o círculo cinza marca onde o dedo tocou. A gravação do simulador do iOS não mostra os toques.
- Os vídeos foram gravados no emulador Android (API 36) e no simulador iPhone 17 (iOS 26.5), com o app em português.

---

## 1. Lista e filtro de período

O parceiro abre a tela e vê o resumo no topo: quantas indicações foram aprovadas e o valor total da comissão. Abaixo vem a lista, agrupada por dia, com o dia de hoje primeiro. Ao trocar o período, o resumo e a lista mudam juntos. O funil fica com um ponto verde quando há filtro ativo, e **Limpar filtros** volta tudo ao início.

**O que conferir**
- Ao abrir: **Indicações válidas 15 · R$ 7.070,00**, com o grupo "HOJE, 12 DE MARÇO DE 2026" no topo.
- Mês atual: **4 · R$ 3.660,00**.
- Limpar filtros: volta a **15 · R$ 7.070,00**, e o ponto do funil some.
- Mês anterior: **11 · R$ 3.410,00**, começando em "28 DE FEVEREIRO DE 2026".
- Últimos 30 dias: **11 · R$ 5.830,00**.
- Últimos 90 dias e últimos 180 dias: **15 · R$ 7.070,00**.

### Android

https://github.com/user-attachments/assets/438de299-901c-4036-bee1-610893688057

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=android
[analytics] referrals_filter_applied filter=clear result_count=40 platform=android
[analytics] referrals_filter_applied filter=period value=previous_month result_count=22 platform=android
[analytics] referrals_filter_applied filter=period value=last_30_days result_count=32 platform=android
[analytics] referrals_filter_applied filter=period value=last_90_days result_count=40 platform=android
[analytics] referrals_filter_applied filter=period value=last_180_days result_count=40 platform=android
[analytics] referrals_filter_applied filter=period value=all_time result_count=40 platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/cdff3821-57d6-473b-9cca-22fdb51252f5

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=ios
[analytics] referrals_filter_applied filter=clear result_count=40 platform=ios
[analytics] referrals_filter_applied filter=period value=previous_month result_count=22 platform=ios
[analytics] referrals_filter_applied filter=period value=last_30_days result_count=32 platform=ios
[analytics] referrals_filter_applied filter=period value=last_90_days result_count=40 platform=ios
[analytics] referrals_filter_applied filter=period value=last_180_days result_count=40 platform=ios
[analytics] referrals_filter_applied filter=period value=all_time result_count=40 platform=ios
```

</details>

---

## 2. Filtro de status

Cada indicação tem um status: Válida, Pendente, Em análise, Estornada ou Inválida. Ao escolher um status, a lista mostra só as indicações com ele, e o resumo passa a falar desse status, como "Indicações pendentes". O filtro de status também funciona junto com o de período.

**O que conferir**
- Mês atual + Pendente: **Indicações pendentes 4 · R$ 1.240,00**.
- Todo o período, um status por vez:
  - Pendente: **7 · R$ 2.170,00**
  - Em análise: **6 · R$ 1.860,00**
  - Estornada: **7 · R$ 2.700,00**
  - Inválida: **5 · R$ 3.440,00**
  - Válida: **15 · R$ 7.070,00**

### Android

https://github.com/user-attachments/assets/9724ffca-d294-4565-928e-2d887509e670

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=android
[analytics] referrals_filter_applied filter=status value=pending result_count=4 platform=android
[analytics] referrals_filter_applied filter=clear result_count=40 platform=android
[analytics] referrals_filter_applied filter=status value=pending result_count=7 platform=android
[analytics] referrals_filter_applied filter=status value=in_review result_count=6 platform=android
[analytics] referrals_filter_applied filter=status value=reversed result_count=7 platform=android
[analytics] referrals_filter_applied filter=status value=invalid result_count=5 platform=android
[analytics] referrals_filter_applied filter=status value=valid result_count=15 platform=android
[analytics] referrals_filter_applied filter=clear result_count=40 platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/335d388d-53bf-4c65-a122-9c725d8424c1

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=ios
[analytics] referrals_filter_applied filter=status value=pending result_count=4 platform=ios
[analytics] referrals_filter_applied filter=clear result_count=40 platform=ios
[analytics] referrals_filter_applied filter=status value=pending result_count=7 platform=ios
[analytics] referrals_filter_applied filter=status value=in_review result_count=6 platform=ios
[analytics] referrals_filter_applied filter=status value=reversed result_count=7 platform=ios
[analytics] referrals_filter_applied filter=status value=invalid result_count=5 platform=ios
[analytics] referrals_filter_applied filter=status value=valid result_count=15 platform=ios
[analytics] referrals_filter_applied filter=clear result_count=40 platform=ios
```

</details>

---

## 3. Ocultar valores

O ícone de olho esconde os valores em dinheiro, para o parceiro usar o app em público sem expor quanto vai receber. As quantidades continuam visíveis. Os valores ficam escondidos ao trocar de período, ao abrir uma indicação e ao voltar para a lista.

**O que conferir**
- Com o olho ativo, todo valor vira **R$ ••••**, e a quantidade continua (por exemplo, **4**).
- Trocar o período mantém os valores escondidos.
- No detalhe de Gabrielle V, o valor também aparece como **R$ ••••**.
- Ao voltar, a lista continua no Mês atual e com os valores escondidos.
- Ao tocar no olho de novo, os valores voltam.

### Android

https://github.com/user-attachments/assets/66ba6fc3-dcd1-487c-8530-29ecdca425cf

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=android
[analytics] referrals_filter_applied filter=period value=previous_month result_count=22 platform=android
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=android
[analytics] referral_detail_opened status=valid platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/a7595551-d274-4b98-aa18-6a26cb4a778a

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=ios
[analytics] referrals_filter_applied filter=period value=previous_month result_count=22 platform=ios
[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=ios
[analytics] referral_detail_opened status=valid platform=ios
```

</details>

---

## 4. Detalhe da indicação

Ao tocar numa indicação, o parceiro vê os dados dela e uma explicação do que fazer agora. Quando a indicação está pendente, o cliente ainda não terminou a compra, e um botão abre o compartilhamento do celular com o link para reenviar ao cliente.

**O que conferir**
- **Gabrielle V**: Válida, R$ 310,00, T3 Ton Max, Link de indicação, Boleto, **12/03/2026 às 11:42**, "Sua comissão está confirmada e você não precisa fazer mais nada.", sem botão.
- **Thay S** (boleto) e **Joca C** (cartão): Pendente, "O cliente ainda não finalizou a compra, então reenvie o link para ele concluir.", e o botão **Reenviar link ao cliente** abre o compartilhamento com uma mensagem e o link, sem valor em dinheiro.
- **Uira S**: Em análise, "Estamos conferindo esta indicação…", sem botão.

### Android

https://github.com/user-attachments/assets/bf13116d-7efc-44ac-aa15-000b77c2894d

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referral_detail_opened status=valid platform=android
[analytics] referral_detail_opened status=pending platform=android
[analytics] referral_link_shared placement=detail platform=android
[analytics] referral_detail_opened status=pending platform=android
[analytics] referral_link_shared placement=detail platform=android
[analytics] referral_detail_opened status=in_review platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/fdad9fc5-83ce-42bd-8bf9-524d152b9d66

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referral_detail_opened status=valid platform=ios
[analytics] referral_detail_opened status=pending platform=ios
[analytics] referral_link_shared placement=detail platform=ios
[analytics] referral_detail_opened status=pending platform=ios
[analytics] referral_link_shared placement=detail platform=ios
[analytics] referral_detail_opened status=in_review platform=ios
```

</details>

---

## 5. Sem indicação hoje

Neste cenário, "hoje" é **15/06/2026** e ninguém foi indicado no dia. A tela mostra a **Missão do dia**, um convite para compartilhar o link. Quando um filtro não encontra nada, a tela avisa e oferece **Limpar filtros**, e a missão continua visível.

**O que conferir**
- Ao abrir: a Missão do dia abaixo do resumo, com **15 · R$ 7.070,00**.
- **Compartilhar meu link** abre o compartilhamento com o link.
- Mês atual: "Nenhuma indicação encontrada", com o botão **Limpar filtros**.
- Limpar filtros: a lista volta, com **15 · R$ 7.070,00**.
- Últimos 90 dias: sem resultado. Últimos 180 dias: a lista volta.

### Android

https://github.com/user-attachments/assets/1016b9ea-1880-4d69-a6fc-cf6901490803

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=true item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referral_link_shared placement=daily_mission platform=android
[analytics] referrals_filter_applied filter=period value=current_month result_count=0 platform=android
[analytics] referrals_filter_applied filter=clear result_count=40 platform=android
[analytics] referrals_filter_applied filter=period value=last_90_days result_count=0 platform=android
[analytics] referrals_filter_applied filter=period value=last_180_days result_count=40 platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/ac6640d5-7651-46b4-aea1-4a4fb7c6018b

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=true item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referral_link_shared placement=daily_mission platform=ios
[analytics] referrals_filter_applied filter=period value=current_month result_count=0 platform=ios
[analytics] referrals_filter_applied filter=clear result_count=40 platform=ios
[analytics] referrals_filter_applied filter=period value=last_90_days result_count=0 platform=ios
[analytics] referrals_filter_applied filter=period value=last_180_days result_count=40 platform=ios
```

</details>

---

## 6. Primeira vez

É o que vê um parceiro que ainda não indicou ninguém. Em vez de uma lista vazia, a tela explica como começar e oferece o link para compartilhar.

**O que conferir**
- Ilustração, o título "Sua primeira indicação começa aqui", o texto de apoio e o botão **Compartilhar meu link**.
- Sem filtros, resumo ou missão.
- O botão abre o compartilhamento com o link.

### Android

https://github.com/user-attachments/assets/4fde1a30-f12e-47b4-b7c4-28ff816adf7a

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=empty daily_mission_visible=false item_count=0 unknown_count=0 discarded_count=0 platform=android
[analytics] referral_link_shared placement=empty_state platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/67b5974c-7acf-446a-b83f-de4e3f676d9c

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=empty daily_mission_visible=false item_count=0 unknown_count=0 discarded_count=0 platform=ios
[analytics] referral_link_shared placement=empty_state platform=ios
```

</details>

---

## 7. Erro e depois sucesso

Neste cenário, a primeira tentativa de carregar a lista falha de propósito. A tela explica o problema e oferece duas saídas: tentar de novo ou compartilhar o link mesmo sem a lista. Na segunda tentativa, a lista carrega.

**O que conferir**
- "Não foi possível carregar suas indicações", com os botões **Tentar novamente** e **Compartilhar meu link**.
- Compartilhar meu link abre o compartilhamento, mesmo sem a lista.
- Tentar novamente mostra o esqueleto de carregamento e depois a lista com **15 · R$ 7.070,00**.

### Android

https://github.com/user-attachments/assets/d1335656-0a93-4d69-be3d-bc7a449a0eed

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=error daily_mission_visible=false item_count=0 unknown_count=0 discarded_count=0 platform=android
[analytics] referral_link_shared placement=error_state platform=android
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/71988f39-2470-4888-9efa-597631e13d24

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=error daily_mission_visible=false item_count=0 unknown_count=0 discarded_count=0 platform=ios
[analytics] referral_link_shared placement=error_state platform=ios
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
```

</details>

---

## 8. Carregamento lento

Neste cenário, os dados demoram 2 segundos para chegar. Enquanto isso, a tela mostra um esqueleto cinza no lugar do resumo e de três itens, e os filtros ficam desabilitados. Quando os dados chegam, o conteúdo ocupa o mesmo lugar, sem a tela pular.

**O que conferir**
- Por cerca de 2 segundos: o esqueleto do resumo e de 3 itens, com os filtros apagados.
- Depois: a lista com **15 · R$ 7.070,00**, no mesmo lugar do esqueleto.

### Android

https://github.com/user-attachments/assets/819930e2-fd99-42a8-a253-01e92bc63f90

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/7d781520-c6a2-45fa-ae1b-c97d2101c06e

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
```

</details>

---

## 9. Fonte grande

Quem enxerga com dificuldade aumenta a fonte do celular. A tela se adapta: os valores não são cortados, o resumo empilha as duas colunas, e o detalhe rola sem cortar o texto. No Android, a fonte está em 200%. No iOS, está no tamanho de acessibilidade equivalente (o segundo nível de "Tamanhos maiores").

**O que conferir**
- Nenhum valor cortado na lista.
- O resumo mostra "Indicações válidas" em cima e "Valor total" embaixo, em vez de lado a lado.
- O detalhe de Gabrielle V aparece inteiro, com a data numa linha própria.

### Android

https://github.com/user-attachments/assets/448f0d8a-40ab-4167-8ef0-66fa4c227060

<details>
<summary>Eventos gerados no Android</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=android
[analytics] referral_detail_opened status=valid platform=android
```

</details>

### IOS

https://github.com/user-attachments/assets/e349d07c-df1c-45bc-8027-469694dc1918

<details>
<summary>Eventos gerados no iOS</summary>

```
[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios
[analytics] referral_detail_opened status=valid platform=ios
```

</details>