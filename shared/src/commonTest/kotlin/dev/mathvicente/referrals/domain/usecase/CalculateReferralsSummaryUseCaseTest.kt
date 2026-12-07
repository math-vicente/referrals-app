package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsSummary
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.referral
import kotlin.test.Test
import kotlin.test.assertEquals

class CalculateReferralsSummaryUseCaseTest {

    private val calendar = calendarAt()
    private val summarize = CalculateReferralsSummaryUseCase()
    private val filter = FilterReferralsUseCase(calendar)
    private val group = GroupReferralsByDayUseCase(calendar)

    /** CA-06, parte de domínio (RN-09, RN-10): em Todos, o resumo é de Válidas e soma só as Válidas. */
    @Test
    fun givenStatusAll_whenSummarizing_thenSumsOnlyValidReferrals() {
        val slice = listOf(
            referral("ind_001", status = ReferralStatus.VALID, cents = 31_000),
            referral("ind_002", status = ReferralStatus.VALID, cents = 15_000),
            referral("ind_003", status = ReferralStatus.PENDING, cents = 20_000),
            referral("ind_004", status = ReferralStatus.INVALID, cents = 9_900),
        )

        val summary = summarize(slice, StatusFilter.All)

        assertEquals(ReferralsSummary(ReferralStatus.VALID, count = 2, total = Money(46_000)), summary)
    }

    /** CA-07, parte de domínio (RN-09, RN-10): com Pendente filtrado, o resumo é de Pendentes e soma só elas. */
    @Test
    fun givenPendingFilter_whenSummarizing_thenSumsOnlyPendingReferrals() {
        val referrals = listOf(
            referral("ind_001", status = ReferralStatus.PENDING, cents = 31_000),
            referral("ind_002", status = ReferralStatus.PENDING, cents = 12_345),
            referral("ind_003", status = ReferralStatus.VALID, cents = 50_000),
        )
        val filters = ReferralFilters.Default.copy(status = StatusFilter.Only(ReferralStatus.PENDING))

        val summary = summarize(filter(referrals, filters), filters.status)

        assertEquals(ReferralsSummary(ReferralStatus.PENDING, count = 2, total = Money(43_345)), summary)
    }

    /** CA-08 (RN-02, RN-10): uma indicação "Em atualização" no recorte não muda a quantidade nem o total. */
    @Test
    fun givenUnknownReferralInSlice_whenSummarizing_thenCountAndTotalAreUnchanged() {
        val valid = referral("ind_001", status = ReferralStatus.VALID, cents = 10_000)
        val unknown = referral("ind_002", status = ReferralStatus.UNKNOWN, cents = 99_999)

        val withUnknown = summarize(listOf(valid, unknown), StatusFilter.All)
        val withoutUnknown = summarize(listOf(valid), StatusFilter.All)

        assertEquals(ReferralsSummary(ReferralStatus.VALID, count = 1, total = Money(10_000)), withUnknown)
        assertEquals(withoutUnknown, withUnknown)
    }

    /** CA-24 (RN-10, RN-11): em qualquer combinação, o resumo bate com os itens da lista que têm o status do resumo. */
    @Test
    fun givenAnyFilterCombination_whenFilteringAndSummarizing_thenSummaryCountEqualsListItemsWithSummaryStatus() {
        val referrals = listOf(
            referral("ind_001", "2026-03-12T14:00:00Z", ReferralStatus.VALID, 31_000),
            referral("ind_002", "2026-03-12T01:40:00Z", ReferralStatus.PENDING, 12_345),
            referral("ind_003", "2026-03-05T14:00:00Z", ReferralStatus.IN_REVIEW, 20_000),
            referral("ind_004", "2026-03-01T01:30:17Z", ReferralStatus.VALID, 15_050),
            referral("ind_005", "2026-02-20T14:00:00Z", ReferralStatus.REVERSED, 40_000),
            referral("ind_006", "2026-02-11T03:00:00Z", ReferralStatus.INVALID, 9_900),
            referral("ind_007", "2026-02-01T12:00:00Z", ReferralStatus.UNKNOWN, 77_700),
            referral("ind_008", "2026-01-15T12:00:00Z", ReferralStatus.VALID, 5_001),
            referral("ind_009", "2025-12-13T12:00:00Z", ReferralStatus.PENDING, 30_000),
            referral("ind_010", "2025-11-02T12:00:00Z", ReferralStatus.VALID, 18_000),
            referral("ind_011", "2025-09-14T12:00:00Z", ReferralStatus.INVALID, 3_000),
            referral("ind_012", "2025-09-13T12:00:00Z", ReferralStatus.VALID, 25_000),
        )
        val statusFilters = listOf(StatusFilter.All) +
            ReferralStatus.entries.filter { it != ReferralStatus.UNKNOWN }.map { StatusFilter.Only(it) }

        var combinations = 0
        statusFilters.forEach { status ->
            PeriodFilter.entries.forEach { period ->
                val filters = ReferralFilters(status, period)
                val slice = filter(referrals, filters)
                val summary = summarize(slice, filters.status)
                val listed = group(slice).flatMap { it.referrals }
                val listedWithSummaryStatus = listed.filter { it.status == summary.status }

                assertEquals(slice.size, listed.size, "lista e recorte divergem em $filters")
                assertEquals(listedWithSummaryStatus.size, summary.count, "quantidade em $filters")
                assertEquals(
                    listedWithSummaryStatus.sumOf { it.amount.cents },
                    summary.total.cents,
                    "total em $filters",
                )
                combinations++
            }
        }
        assertEquals(36, combinations)
    }
}
