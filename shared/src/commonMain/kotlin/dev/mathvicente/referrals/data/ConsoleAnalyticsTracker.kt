package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.AnalyticsTracker

/** A plataforma que todo evento leva na propriedade global `platform` (analytics.md). */
enum class AnalyticsPlatform { ANDROID, IOS }

/**
 * Imprime uma linha por evento, sem integração real (analytics.md):
 * `[analytics] referral_detail_opened status=pending platform=ios`.
 */
class ConsoleAnalyticsTracker(
    private val platform: AnalyticsPlatform,
    private val sink: (String) -> Unit = ::println,
) : AnalyticsTracker {

    override fun track(event: AnalyticsEvent) {
        val (name, properties) = describe(event)
        sink(analyticsLine(name, properties, platform))
    }

    /**
     * O nome e as propriedades em snake_case de cada evento.
     * [AnalyticsEvent] ainda não tem subtipos, então nenhum evento chega aqui. No passo 4, este corpo vira um
     * `when (event)` exaustivo, sem `else`, com um ramo por subtipo.
     */
    private fun describe(event: AnalyticsEvent): Pair<String, List<Pair<String, String>>> =
        throw UnsupportedOperationException("AnalyticsEvent sem subtipos: ${event::class.simpleName}")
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
