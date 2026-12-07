package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class PeriodFilterTest {

    private val march12 = LocalDate(2026, 3, 12)

    /** CA-18 (RN-06): Mês atual e Mês anterior para hoje = 12/03/2026. */
    @Test
    fun givenToday12Mar2026_whenRangeForMonths_thenCurrentAndPreviousMonthIntervals() {
        assertEquals(
            DateInterval(LocalDate(2026, 3, 1), LocalDate(2026, 4, 1)),
            PeriodFilter.CURRENT_MONTH.rangeFor(march12),
        )
        assertEquals(
            DateInterval(LocalDate(2026, 2, 1), LocalDate(2026, 3, 1)),
            PeriodFilter.PREVIOUS_MONTH.rangeFor(march12),
        )
    }

    /** CA-18, borda da REQ-002 (RN-06): no último dia do mês, Mês atual inclui hoje e termina no dia 1 seguinte. */
    @Test
    fun givenTodayLastDayOfMonth_whenRangeForCurrentMonth_thenIncludesTodayAndEndsNextMonth() {
        val march31 = LocalDate(2026, 3, 31)
        val interval = PeriodFilter.CURRENT_MONTH.rangeFor(march31)!!

        assertEquals(DateInterval(LocalDate(2026, 3, 1), LocalDate(2026, 4, 1)), interval)
        assertTrue(march31 in interval)
        assertTrue(LocalDate(2026, 3, 1) in interval)
        assertFalse(LocalDate(2026, 4, 1) in interval)
        assertFalse(LocalDate(2026, 2, 28) in interval)
    }

    /** CA-18 (RN-06): Todo o período não tem limite. */
    @Test
    fun givenAllTime_whenRangeFor_thenNoLimit() {
        assertNull(PeriodFilter.ALL_TIME.rangeFor(march12))
    }

    /** CA-20 (RN-06): Últimos N dias contam hoje e vão até amanhã, exclusivo. */
    @Test
    fun givenToday12Mar2026_whenRangeForLastNDays_thenIntervalsIncludeToday() {
        val tomorrow = LocalDate(2026, 3, 13)

        assertEquals(DateInterval(LocalDate(2026, 2, 11), tomorrow), PeriodFilter.LAST_30_DAYS.rangeFor(march12))
        assertEquals(DateInterval(LocalDate(2025, 12, 13), tomorrow), PeriodFilter.LAST_90_DAYS.rangeFor(march12))
        assertEquals(DateInterval(LocalDate(2025, 9, 14), tomorrow), PeriodFilter.LAST_180_DAYS.rangeFor(march12))
    }

    /** CA-21 (RN-06): em 1º de janeiro, Mês anterior é dezembro do ano anterior. */
    @Test
    fun givenToday1Jan2027_whenRangeForPreviousMonth_thenDecemberOfPreviousYear() {
        val january1 = LocalDate(2027, 1, 1)

        assertEquals(
            DateInterval(LocalDate(2026, 12, 1), LocalDate(2027, 1, 1)),
            PeriodFilter.PREVIOUS_MONTH.rangeFor(january1),
        )
        assertEquals(
            DateInterval(LocalDate(2027, 1, 1), LocalDate(2027, 2, 1)),
            PeriodFilter.CURRENT_MONTH.rangeFor(january1),
        )
    }
}
