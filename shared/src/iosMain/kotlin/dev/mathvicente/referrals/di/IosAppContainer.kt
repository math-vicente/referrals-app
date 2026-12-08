package dev.mathvicente.referrals.di

import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.platform.IosDateFormatter
import dev.mathvicente.referrals.platform.IosMoneyFormatter
import dev.mathvicente.referrals.platform.IosShareLauncher

/**
 * Cria o [AppContainer] do release no iOS, com as implementações nativas, o arquivo real e o relógio do sistema
 * (system-design, Montagem de dependências). O `MainViewController` chama uma vez, no release.
 */
internal fun iosAppContainer(): AppContainer = AppContainer(
    moneyFormatter = IosMoneyFormatter(),
    dateFormatter = IosDateFormatter(),
    shareLauncher = IosShareLauncher(),
    analyticsPlatform = AnalyticsPlatform.IOS,
)

/**
 * Cria o [AppContainer] de uma entrada no [scenario] de debug: a fonte, o relógio e o fuso vêm do cenário.
 * O `DebugApp` chama a cada entrada num cenário.
 */
internal fun iosAppContainer(scenario: DebugScenario): AppContainer = AppContainer(
    moneyFormatter = IosMoneyFormatter(),
    dateFormatter = IosDateFormatter(),
    shareLauncher = IosShareLauncher(),
    analyticsPlatform = AnalyticsPlatform.IOS,
    dataSource = scenario.dataSource(),
    clock = scenario.clock,
    timeZone = scenario.timeZone,
)
