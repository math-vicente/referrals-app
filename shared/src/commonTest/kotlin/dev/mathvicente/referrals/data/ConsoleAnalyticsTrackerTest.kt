package dev.mathvicente.referrals.data

import kotlin.test.Test
import kotlin.test.assertEquals

class ConsoleAnalyticsTrackerTest {

    /** analytics.md, Implementação: a linha do console segue o exemplo da spec, com `platform` por último. */
    @Test
    fun givenEventNameAndProperties_whenFormattingLine_thenMatchesConsoleFormat() {
        val line = analyticsLine("referral_detail_opened", listOf("status" to "pending"), AnalyticsPlatform.IOS)

        assertEquals("[analytics] referral_detail_opened status=pending platform=ios", line)
    }

    /** analytics.md, Globais: sem propriedades, a linha ainda leva `platform`, e as propriedades mantêm a ordem dada. */
    @Test
    fun givenNoProperties_whenFormattingLine_thenPrintsOnlyNameAndPlatform() {
        assertEquals("[analytics] x platform=android", analyticsLine("x", emptyList(), AnalyticsPlatform.ANDROID))
        assertEquals(
            "[analytics] y b=2 a=1 platform=android",
            analyticsLine("y", listOf("b" to "2", "a" to "1"), AnalyticsPlatform.ANDROID),
        )
    }
}
