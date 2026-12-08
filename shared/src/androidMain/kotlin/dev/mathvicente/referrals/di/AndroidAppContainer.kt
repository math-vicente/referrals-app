package dev.mathvicente.referrals.di

import android.content.Context
import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.platform.AndroidDateFormatter
import dev.mathvicente.referrals.platform.AndroidMoneyFormatter
import dev.mathvicente.referrals.platform.AndroidShareLauncher

/**
 * O [AppContainer] do release no Android, com as implementações nativas, o arquivo real e o relógio do
 * sistema (system-design, Montagem de dependências). Guarda só o `applicationContext`, nunca a `Activity`.
 */
public fun androidAppContainer(context: Context): AppContainer = AppContainer(
    moneyFormatter = AndroidMoneyFormatter(),
    dateFormatter = AndroidDateFormatter(),
    shareLauncher = AndroidShareLauncher(context.applicationContext),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
)

/** O [AppContainer] de uma entrada no [scenario] de debug: a fonte, o relógio e o fuso vêm do cenário. */
public fun androidAppContainer(context: Context, scenario: DebugScenario): AppContainer = AppContainer(
    moneyFormatter = AndroidMoneyFormatter(),
    dateFormatter = AndroidDateFormatter(),
    shareLauncher = AndroidShareLauncher(context.applicationContext),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
    dataSource = scenario.dataSource(),
    clock = scenario.clock,
    timeZone = scenario.timeZone,
)
