package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.PeriodFilter
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.calendarAt
import dev.mathvicente.referrals.domain.referral
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HasReferralTodayUseCaseTest {

    private val calendar = calendarAt()
    private val hasReferralToday = HasReferralTodayUseCase(calendar)

    /** CA-11, parte de domínio (RN-17, RN-03): sem indicação na data local de hoje, devolve falso. */
    @Test
    fun givenNoReferralOnLocalToday_whenChecking_thenFalse() {
        val referrals = listOf(
            referral("ind_001", "2026-03-11T14:00:00Z"),
            referral("ind_002", "2026-03-12T02:00:00Z"), // 11/03 23:00 em SP
        )

        assertFalse(hasReferralToday(referrals))
        assertFalse(hasReferralToday(emptyList()))
    }

    /** CA-12, parte de domínio (RN-17): olha a lista inteira; um filtro que esconde a de hoje não muda a resposta. */
    @Test
    fun givenReferralTodayAndAnyFilter_whenChecking_thenTrue() {
        val referrals = listOf(
            referral("ind_001", "2026-03-12T14:00:00Z"),
            referral("ind_002", "2026-02-20T14:00:00Z"),
        )
        val previousMonth = FilterReferralsUseCase(calendar)(
            referrals,
            ReferralFilters.Default.copy(period = PeriodFilter.PREVIOUS_MONTH),
        )

        assertFalse(hasReferralToday(previousMonth))
        assertTrue(hasReferralToday(referrals))
    }
}
