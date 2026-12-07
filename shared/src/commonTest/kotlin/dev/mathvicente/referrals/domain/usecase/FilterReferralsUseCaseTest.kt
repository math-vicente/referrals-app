package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.StatusFilter
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.referral
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FilterReferralsUseCaseTest {

    private val filter = FilterReferralsUseCase(calendarAt())
    private val summarize = CalculateReferralsSummaryUseCase()

    /** CA-16, parte de domínio (RN-04, RN-07, RN-09): Pendente deixa só as Pendentes, e o resumo é de Pendentes. */
    @Test
    fun givenPendingStatus_whenFiltering_thenOnlyPendingAndSummaryIsPending() {
        val referrals = ReferralStatus.entries.mapIndexed { i, status -> referral("ind_00$i", status = status) }
        val filters = ReferralFilters.Default.copy(status = StatusFilter.Only(ReferralStatus.PENDING))

        val slice = filter(referrals, filters)

        assertEquals(listOf(ReferralStatus.PENDING), slice.map { it.status })
        assertEquals(ReferralStatus.PENDING, summarize(slice, filters.status).status)
    }

    /** CA-16, borda da REQ-002 (RN-02): "Em atualização" aparece só com o status em Todos. */
    @Test
    fun givenUnknownReferral_whenFilteringAllOrAStatus_thenOnlyAllKeepsIt() {
        val unknown = referral("ind_001", status = ReferralStatus.UNKNOWN)

        assertEquals(listOf(unknown), filter(listOf(unknown), ReferralFilters.Default))
        ReferralStatus.entries.filter { it != ReferralStatus.UNKNOWN }.forEach { status ->
            val filters = ReferralFilters.Default.copy(status = StatusFilter.Only(status))
            assertTrue(filter(listOf(unknown), filters).isEmpty(), "$status não deveria incluir UNKNOWN")
        }
    }

    /** CA-17 (RN-06, RN-07): com Pendente, escolher Mês atual deixa só Pendentes do mês, e o status continua. */
    @Test
    fun givenPendingStatus_whenSelectingCurrentMonth_thenOnlyPendingOfCurrentMonthAndStatusKept() {
        val pendingMarch = referral("ind_001", "2026-03-05T14:00:00Z", ReferralStatus.PENDING)
        val pendingFebruary = referral("ind_002", "2026-02-20T14:00:00Z", ReferralStatus.PENDING)
        val validMarch = referral("ind_003", "2026-03-05T14:00:00Z", ReferralStatus.VALID)
        val pending = ReferralFilters.Default.copy(status = StatusFilter.Only(ReferralStatus.PENDING))

        val filters = pending.copy(period = PeriodFilter.CURRENT_MONTH)
        val slice = filter(listOf(pendingMarch, pendingFebruary, validMarch), filters)

        assertEquals(listOf(pendingMarch), slice)
        assertEquals(StatusFilter.Only(ReferralStatus.PENDING), filters.status)
    }

    /** CA-19 (RN-03, RN-06): 01/03 às 01:30 UTC é 28/02 em São Paulo: entra no Mês anterior, não no atual. */
    @Test
    fun givenSaoPauloAndFirstOfMarchEarlyUtc_whenFilteringByMonth_thenPreviousMonthNotCurrent() {
        val earlyMarchUtc = referral("ind_001", "2026-03-01T01:30:17Z")

        val previous = filter(listOf(earlyMarchUtc), ReferralFilters.Default.copy(period = PeriodFilter.PREVIOUS_MONTH))
        val current = filter(listOf(earlyMarchUtc), ReferralFilters.Default.copy(period = PeriodFilter.CURRENT_MONTH))

        assertEquals(listOf(earlyMarchUtc), previous)
        assertTrue(current.isEmpty())
    }

    /** CA-20 (RN-03, RN-06): o primeiro dia local de Últimos 30 dias entra; o dia anterior fica fora. */
    @Test
    fun givenLast30Days_whenFilteringAtLocalMidnightBorder_thenFirstDayInAndDayBeforeOut() {
        val firstDay = referral("ind_001", "2026-02-11T03:00:00Z") // 11/02 00:00 em SP
        val dayBefore = referral("ind_002", "2026-02-11T02:59:59Z") // 10/02 23:59 em SP
        val today = referral("ind_003", "2026-03-13T02:59:59Z") // 12/03 23:59 em SP
        val tomorrow = referral("ind_004", "2026-03-13T03:00:00Z") // 13/03 00:00 em SP

        val slice = filter(
            listOf(firstDay, dayBefore, today, tomorrow),
            ReferralFilters.Default.copy(period = PeriodFilter.LAST_30_DAYS),
        )

        assertEquals(listOf(firstDay, today), slice)
    }

    /** CA-22 (RN-07): com Mês anterior, escolher Válida mantém o período. */
    @Test
    fun givenPreviousMonth_whenSelectingValid_thenPeriodStaysPreviousMonth() {
        val validFebruary = referral("ind_001", "2026-02-20T14:00:00Z", ReferralStatus.VALID)
        val validMarch = referral("ind_002", "2026-03-05T14:00:00Z", ReferralStatus.VALID)
        val pendingFebruary = referral("ind_003", "2026-02-20T14:00:00Z", ReferralStatus.PENDING)
        val previousMonth = ReferralFilters.Default.copy(period = PeriodFilter.PREVIOUS_MONTH)

        val filters = previousMonth.copy(status = StatusFilter.Only(ReferralStatus.VALID))
        val slice = filter(listOf(validFebruary, validMarch, pendingFebruary), filters)

        assertEquals(listOf(validFebruary), slice)
        assertEquals(PeriodFilter.PREVIOUS_MONTH, filters.period)
    }
}
