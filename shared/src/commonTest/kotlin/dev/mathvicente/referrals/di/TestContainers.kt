package dev.mathvicente.referrals.di

import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.data.InlineDispatcher
import dev.mathvicente.referrals.data.ReferralsDataSource
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.domain.FixedClock
import dev.mathvicente.referrals.domain.SaoPaulo
import dev.mathvicente.referrals.domain.TODAY_NOON
import dev.mathvicente.referrals.presentation.FakeDateFormatter
import dev.mathvicente.referrals.presentation.FakeMoneyFormatter
import dev.mathvicente.referrals.presentation.FakeShareLauncher
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

/*
 * Containers reais para os testes de integração da raiz do app (system-design, Testes): o `AppContainer`
 * verdadeiro, com os formatadores e o compartilhamento falsos e uma fonte falsa no lugar do arquivo.
 */

/** O container do release, com a [source] falsa e o relógio fixo em 12/03/2026, em São Paulo. */
internal fun testAppContainer(
    source: ReferralsDataSource,
    clock: Clock = FixedClock(Instant.parse(TODAY_NOON)),
    timeZone: TimeZone = SaoPaulo,
): AppContainer = AppContainer(
    moneyFormatter = FakeMoneyFormatter(),
    dateFormatter = FakeDateFormatter(),
    shareLauncher = FakeShareLauncher(),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
    dataSource = source,
    clock = clock,
    timeZone = timeZone,
    parseDispatcher = InlineDispatcher,
)

/** O container de uma entrada no [scenario], como o das fábricas dos hosts, com a fonte do cenário sobre a [base] falsa. */
internal fun scenarioTestContainer(scenario: DebugScenario, base: ReferralsDataSource): AppContainer =
    testAppContainer(source = scenario.dataSource(base), clock = scenario.clock, timeZone = scenario.timeZone)
