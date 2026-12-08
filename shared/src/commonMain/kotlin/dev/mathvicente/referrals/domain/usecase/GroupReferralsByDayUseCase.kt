package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.DayGroup
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar

/**
 * Agrupa o recorte pela data local (RN-12): os dias do mais recente ao mais antigo; no dia,
 * o `createdAt` mais recente primeiro e, no empate, o `id` crescente. Marca o grupo de hoje (RN-13).
 */
internal class GroupReferralsByDayUseCase(private val calendar: ReferralCalendar) {

    operator fun invoke(slice: List<Referral>): List<DayGroup> {
        val today = calendar.today()
        return slice
            .sortedWith(compareByDescending<Referral> { it.createdAt }.thenBy { it.id })
            .groupBy { calendar.localDate(it.createdAt) }
            .entries
            .sortedByDescending { it.key }
            .map { (date, referrals) -> DayGroup(date, isToday = date == today, referrals = referrals) }
    }
}
