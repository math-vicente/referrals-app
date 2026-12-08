package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar

/**
 * Diz se alguma indicação tem a data local de hoje (RN-17). Recebe a lista inteira,
 * não o recorte: os filtros não mudam a missão do dia.
 */
internal class HasReferralTodayUseCase(private val calendar: ReferralCalendar) {

    operator fun invoke(referrals: List<Referral>): Boolean {
        val today = calendar.today()
        return referrals.any { calendar.localDate(it.createdAt) == today }
    }
}
