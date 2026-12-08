package dev.mathvicente.referrals.di

import android.content.Context
import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.platform.AndroidDateFormatter
import dev.mathvicente.referrals.platform.AndroidMoneyFormatter
import dev.mathvicente.referrals.platform.AndroidShareLauncher

/**
 * O [AppContainer] do Android, com as implementações nativas (system-design, Montagem de dependências).
 * Guarda só o `applicationContext`, nunca a `Activity`.
 */
fun androidAppContainer(context: Context): AppContainer = AppContainer(
    moneyFormatter = AndroidMoneyFormatter(),
    dateFormatter = AndroidDateFormatter(),
    shareLauncher = AndroidShareLauncher(context.applicationContext),
    analyticsPlatform = AnalyticsPlatform.ANDROID,
)
