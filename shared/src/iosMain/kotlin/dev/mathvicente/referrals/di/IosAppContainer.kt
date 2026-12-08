package dev.mathvicente.referrals.di

import dev.mathvicente.referrals.data.AnalyticsPlatform
import dev.mathvicente.referrals.platform.IosDateFormatter
import dev.mathvicente.referrals.platform.IosMoneyFormatter
import dev.mathvicente.referrals.platform.IosShareLauncher

/** O [AppContainer] do iOS, com as implementações nativas (system-design, Montagem de dependências). */
fun iosAppContainer(): AppContainer = AppContainer(
    moneyFormatter = IosMoneyFormatter(),
    dateFormatter = IosDateFormatter(),
    shareLauncher = IosShareLauncher(),
    analyticsPlatform = AnalyticsPlatform.IOS,
)
