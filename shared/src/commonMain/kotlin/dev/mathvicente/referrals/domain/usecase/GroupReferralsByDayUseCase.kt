package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.DayGroup
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar

/**
 * Agrupa o recorte pela data local (RN-12). Cada [DayGroup] vira um cabeçalho de data e os seus itens na lista.
 * O `ReferralsViewModel` chama com o recorte, a cada mudança de filtro.
 *
 * Regras:
 * - Os dias vão do mais recente ao mais antigo.
 * - No dia, o `createdAt` mais recente vem primeiro. No empate, vale o `id` crescente.
 * - O grupo de hoje é marcado (RN-13).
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
