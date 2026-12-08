package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralCalendar
import dev.mathvicente.referrals.domain.ReferralFilters
import dev.mathvicente.referrals.domain.StatusFilter

/**
 * Calcula o recorte: as indicações que passam no filtro de status **e** no de período (RN-04 a RN-07).
 * O `ReferralsViewModel` chama com a lista inteira e os filtros atuais. O resumo e os grupos do dia saem
 * deste mesmo recorte.
 *
 * Regras:
 * - O período usa as datas locais de [calendar] (RN-03).
 * - A ordem da entrada é mantida.
 */
internal class FilterReferralsUseCase(private val calendar: ReferralCalendar) {

    operator fun invoke(referrals: List<Referral>, filters: ReferralFilters): List<Referral> {
        val interval = filters.period.rangeFor(calendar.today())
        return referrals.filter { referral ->
            val statusMatches = when (val status = filters.status) {
                StatusFilter.All -> true
                is StatusFilter.Only -> referral.status == status.status
            }
            statusMatches && (interval == null || calendar.localDate(referral.createdAt) in interval)
        }
    }
}
