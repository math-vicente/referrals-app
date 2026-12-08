# Plano de entrega: Tela de Indicações dos Parceiros

## Objetivo
Define a ordem de construção, quando cada passo está pronto, as convenções de código e como a IA é usada no projeto.

## Passos
Cada passo entra com os seus testes e deixa o app compilando nas duas plataformas.

| # | Passo | Inclui | Pronto quando |
|---|---|---|---|
| 1 | Fundação | projeto pelo template KMP; `shared`, `androidApp` e `iosApp`; tela vazia "Indicações"; `libs.versions.toml`; teste de UI de exemplo | o app abre no Android e no iOS; o teste de exemplo passa no simulador iOS e no emulador Android |
| 2 | Domínio | modelos, `Money`, `ReferralCalendar`, `PeriodFilter.rangeFor`, os 6 use cases, `ReferralGuidance` | testes de CA-01 a CA-08, CA-15 a CA-24 e CA-45 a CA-47 verdes, na JVM e no iOS |
| 3 | Dados | `ReferralDto`, `ReferralMapper`, a fonte de recurso, `ReferralsRepositoryImpl` com `ReferralsLoad`, `ConsoleAnalyticsTracker` | testes de CA-28, CA-34 e CA-35 verdes; o arquivo real é decodificado sem descarte |
| 4 | Apresentação | `MoneyFormatter`, `DateFormatter` e `ShareLauncher` (interfaces e nativos); `ReferralsViewModel` e `ReferralDetailViewModel` | testes de ViewModel de CA-09 a CA-13, CA-25 a CA-33 e CA-52 a CA-58 verdes; formatadores com CA-36 e CA-37 nas 2 plataformas |
| 5 | UI da lista | tema e tokens, componentes da UI-001, `ReferralsScreen` e `ReferralsContent`, folhas de filtro, os 5 estados; o `AppContainer` mínimo, com o relógio real, e as fábricas de cada host | testes de UI de CA-14, CA-25 a CA-33 e CA-38 a CA-42 verdes |
| 6 | Detalhe e navegação | componentes da UI-002, `ReferralDetailScreen`, as 2 rotas, o reenvio do link | testes de UI de CA-44 a CA-51 verdes |
| 7 | Cenários de debug | `DebugScenario`, decoradores da fonte, lista de cenários, hosts com a flag de debug | os 5 cenários abrem no estado certo nas duas plataformas |
| 8 | Verificação | o roteiro do [verification.md](verification.md) | todos os passos do roteiro estão ✅ no Android e no iOS |

Se o prazo apertar, o passo 7 vira só o cenário Padrão. Os passos 1 a 6 e o passo 8 nunca saem.

## Definição de pronto
- [ ] Cada `CA-xx` do passo tem um teste verde, com o ID no KDoc.
- [ ] `./gradlew :shared:allTests` passa, e o app roda no Android e no iOS.
- [ ] Nenhuma regra de negócio em Composable ou em ViewModel: ela fica no domínio.
- [ ] Nenhum relógio do sistema fora do `AppContainer`.
- [ ] Textos novos estão em `strings.xml`, e elementos novos têm semântica de acessibilidade.
- [ ] Eventos novos estão no [analytics.md](../product/analytics.md) e não têm dado pessoal.
- [ ] A spec foi atualizada, se o comportamento mudou.

## Convenções
- **Commits:** em inglês, no imperativo, com o prefixo `feat:`, `fix:`, `refactor:`, `test:`, `docs:` ou `chore:`. Cada commit compila e traz os seus testes.
- **Branches:** `feat/…`, `fix/…` e `docs/…`, uma por passo.
- **Pull request:** o que muda, por quê, como testar e prints do Android e do iOS.

## Uso de IA
- A spec foi escrita para orientar o desenvolvimento com agentes de IA, além disso cada documento de especificação foi estruturado e revisado por uma pessoa.
- No código, o agente segue o [AGENTS.md](../../AGENTS.md) e executa um passo por vez. Uma pessoa revisa cada diff antes do commit.
- A pessoa autora responde por toda decisão e todo código entregue, e consegue explicar cada um.
