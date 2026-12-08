package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.StatusFilter

/** A plataforma que todo evento leva na propriedade global `platform` (analytics.md). */
internal enum class AnalyticsPlatform { ANDROID, IOS }

/**
 * Imprime uma linha por evento, sem integração real (analytics.md):
 * `[analytics] referral_detail_opened status=pending platform=ios`.
 */
internal class ConsoleAnalyticsTracker(
    private val platform: AnalyticsPlatform,
    private val sink: (String) -> Unit = ::println,
) : AnalyticsTracker {

    override fun track(event: AnalyticsEvent) {
        val (name, properties) = describe(event)
        sink(analyticsLine(name, properties, platform))
    }

    /**
     * O nome e as propriedades em snake_case de cada evento, com os valores de enum em minúsculas (analytics.md).
     * O `when` é exaustivo e sem `else`: um subtipo novo não compila sem o seu ramo.
     */
    private fun describe(event: AnalyticsEvent): Pair<String, List<Pair<String, String>>> = when (event) {
        is AnalyticsEvent.ReferralsScreenViewed -> "referrals_screen_viewed" to listOf(
            "content" to event.content.code(),
            "daily_mission_visible" to event.dailyMissionVisible.toString(),
            "item_count" to event.itemCount.toString(),
            "unknown_count" to event.unknownCount.toString(),
            "discarded_count" to event.discardedCount.toString(),
        )
        is AnalyticsEvent.ReferralsFilterApplied.Status -> FILTER_APPLIED to listOf(
            "filter" to "status",
            "value" to event.filter.code(),
            "result_count" to event.resultCount.toString(),
        )
        is AnalyticsEvent.ReferralsFilterApplied.Period -> FILTER_APPLIED to listOf(
            "filter" to "period",
            "value" to event.filter.code(),
            "result_count" to event.resultCount.toString(),
        )
        is AnalyticsEvent.ReferralsFilterApplied.Cleared -> FILTER_APPLIED to listOf(
            "filter" to "clear",
            "result_count" to event.resultCount.toString(),
        )
        is AnalyticsEvent.ReferralDetailOpened -> "referral_detail_opened" to listOf(
            "status" to event.status.code(),
        )
        is AnalyticsEvent.ReferralLinkShared -> "referral_link_shared" to listOf(
            "placement" to event.placement.code(),
        )
    }

    private fun Enum<*>.code(): String = name.lowercase()

    /** Todos é `all`; um status filtrado é o código do status (analytics.md, Códigos). */
    private fun StatusFilter.code(): String = when (this) {
        StatusFilter.All -> "all"
        is StatusFilter.Only -> status.code()
    }

    private companion object {
        const val FILTER_APPLIED = "referrals_filter_applied"
    }
}

/** Monta a linha do console: o nome, as propriedades na ordem dada e, por último, `platform`. */
internal fun analyticsLine(
    name: String,
    properties: List<Pair<String, String>>,
    platform: AnalyticsPlatform,
): String = buildString {
    append("[analytics] ").append(name)
    (properties + ("platform" to platform.name.lowercase())).forEach { (key, value) ->
        append(' ').append(key).append('=').append(value)
    }
}
