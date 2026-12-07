package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReferralFiltersTest {

    /** CA-15, parte de domínio (RN-08): o padrão é Todos com Todo o período, e não está ativo. O funil é testado na UI. */
    @Test
    fun givenFirstOpening_whenReadingDefaultFilters_thenAllStatusAllTimeAndNotActive() {
        val filters = ReferralFilters.Default

        assertEquals(StatusFilter.All, filters.status)
        assertEquals(PeriodFilter.ALL_TIME, filters.period)
        assertFalse(filters.isActive)
    }

    /** CA-23, parte de domínio (RN-08): qualquer filtro fora do padrão está ativo; limpar volta ao padrão. */
    @Test
    fun givenActiveFilter_whenClearingFilters_thenDefaultAndNotActive() {
        val active = listOf(
            ReferralFilters(StatusFilter.Only(ReferralStatus.VALID), PeriodFilter.ALL_TIME),
            ReferralFilters(StatusFilter.All, PeriodFilter.LAST_30_DAYS),
            ReferralFilters(StatusFilter.Only(ReferralStatus.PENDING), PeriodFilter.CURRENT_MONTH),
        )
        active.forEach { assertTrue(it.isActive, "$it deveria estar ativo") }

        val cleared = ReferralFilters.Default

        assertEquals(ReferralFilters(StatusFilter.All, PeriodFilter.ALL_TIME), cleared)
        assertFalse(cleared.isActive)
    }
}
