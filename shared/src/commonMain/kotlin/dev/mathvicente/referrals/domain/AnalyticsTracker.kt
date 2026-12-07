package dev.mathvicente.referrals.domain

/** Registra eventos de produto (analytics.md). Só os ViewModels disparam eventos. */
interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}

/** Os eventos são tipos selados, sem texto livre (analytics.md). Os subtipos entram no passo 4. */
sealed interface AnalyticsEvent
