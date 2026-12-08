package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsTracker
import dev.mathvicente.referrals.domain.StatusFilter

/** A plataforma que todo evento leva na propriedade global `platform` (analytics.md). Cada host passa a sua ao `AppContainer`. */
internal enum class AnalyticsPlatform { ANDROID, IOS }

/**
 * A implementação de [AnalyticsTracker] do app. Imprime uma linha por evento, sem integração real (analytics.md).
 * Serve para ver os eventos no console enquanto não há ferramenta de analytics. O `AppContainer` cria com a
 * plataforma, e o [sink] padrão é o `println`. Os testes passam um [sink] que guarda as linhas.
 *
 * Exemplo de linha: `[analytics] referral_detail_opened status=pending platform=ios`.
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
     * Traduz um evento para o nome e as propriedades da spec, que [track] imprime.
     *
     * Regras:
     * - O nome e as propriedades ficam em snake_case, com os valores de enum em minúsculas (analytics.md).
     * - O `when` é exaustivo e sem `else`: um subtipo novo não compila sem o seu ramo.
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

    /** O código do filtro de status no evento. Todos é `all`, e um status filtrado é o código do status (analytics.md, Códigos). */
    private fun StatusFilter.code(): String = when (this) {
        StatusFilter.All -> "all"
        is StatusFilter.Only -> status.code()
    }

    private companion object {
        const val FILTER_APPLIED = "referrals_filter_applied"
    }
}

/** Monta a linha do console que [ConsoleAnalyticsTracker] imprime: o nome, as propriedades na ordem dada e, por último, `platform`. */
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
