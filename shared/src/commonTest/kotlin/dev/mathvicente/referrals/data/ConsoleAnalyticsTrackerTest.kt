package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.AnalyticsEvent
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.SharePlacement
import dev.mathvicente.referrals.domain.StatusFilter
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

    /**
     * analytics.md (Eventos, Códigos) e verification.md (7.1, 7.2): cada subtipo vira o nome e as propriedades
     * em snake_case, com os valores de enum em minúsculas, e `filter=clear` sai sem `value`.
     */
    @Test
    fun givenEachEvent_whenTracking_thenPrintsSnakeCaseLine() {
        val lines = mutableListOf<String>()
        val tracker = ConsoleAnalyticsTracker(AnalyticsPlatform.IOS, sink = { lines += it })

        listOf(
            AnalyticsEvent.ReferralsScreenViewed(AnalyticsEvent.ReferralsScreenViewed.Content.LOADED, false, 40, 0, 0),
            AnalyticsEvent.ReferralsScreenViewed(AnalyticsEvent.ReferralsScreenViewed.Content.NO_RESULTS, true, 2, 1, 3),
            AnalyticsEvent.ReferralsFilterApplied.Period(PeriodFilter.CURRENT_MONTH, 18),
            AnalyticsEvent.ReferralsFilterApplied.Status(StatusFilter.Only(ReferralStatus.IN_REVIEW), 6),
            AnalyticsEvent.ReferralsFilterApplied.Status(StatusFilter.All, 40),
            AnalyticsEvent.ReferralsFilterApplied.Cleared(40),
            AnalyticsEvent.ReferralDetailOpened(ReferralStatus.PENDING),
            AnalyticsEvent.ReferralLinkShared(SharePlacement.ERROR_STATE),
        ).forEach(tracker::track)

        assertEquals(
            listOf(
                "[analytics] referrals_screen_viewed content=loaded daily_mission_visible=false item_count=40 unknown_count=0 discarded_count=0 platform=ios",
                "[analytics] referrals_screen_viewed content=no_results daily_mission_visible=true item_count=2 unknown_count=1 discarded_count=3 platform=ios",
                "[analytics] referrals_filter_applied filter=period value=current_month result_count=18 platform=ios",
                "[analytics] referrals_filter_applied filter=status value=in_review result_count=6 platform=ios",
                "[analytics] referrals_filter_applied filter=status value=all result_count=40 platform=ios",
                "[analytics] referrals_filter_applied filter=clear result_count=40 platform=ios",
                "[analytics] referral_detail_opened status=pending platform=ios",
                "[analytics] referral_link_shared placement=error_state platform=ios",
            ),
            lines,
        )
    }
}
