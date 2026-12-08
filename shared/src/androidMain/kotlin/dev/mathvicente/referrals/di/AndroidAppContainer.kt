package dev.mathvicente.referrals.di

import android.content.Context
import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.debug.DebugScenario
import dev.mathvicente.referrals.platform.AndroidDateFormatter
import dev.mathvicente.referrals.platform.AndroidMoneyFormatter
import dev.mathvicente.referrals.platform.AndroidShareLauncher

/**
 * Cria o [AppContainer] do release no Android, com as implementações nativas, o arquivo real e o relógio do
 * sistema (system-design, Montagem de dependências). A `MainActivity` chama uma vez, com o seu contexto.
 *
 * Regras:
 * - Guarda só o `applicationContext`, nunca a `Activity`. Assim, o container não segura uma tela já destruída.
 */
public fun androidAppContainer(context: Context): AppContainer = AppContainer(
    moneyFormatter = AndroidMoneyFormatter(),
    dateFormatter = AndroidDateFormatter(),
    shareLauncher = AndroidShareLauncher(context.applicationContext),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
)

/**
 * Cria o [AppContainer] de uma entrada no [scenario] de debug: a fonte, o relógio e o fuso vêm do cenário.
 * O `DebugApp` chama a cada entrada num cenário, pela fábrica que a `MainActivity` passa.
 */
public fun androidAppContainer(context: Context, scenario: DebugScenario): AppContainer = AppContainer(
    moneyFormatter = AndroidMoneyFormatter(),
    dateFormatter = AndroidDateFormatter(),
    shareLauncher = AndroidShareLauncher(context.applicationContext),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
    dataSource = scenario.dataSource(),
    clock = scenario.clock,
    timeZone = scenario.timeZone,
)
