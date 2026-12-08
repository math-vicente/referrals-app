package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsSummary
import dev.mathvicente.referrals.domain.StatusFilter

/**
 * O resumo do recorte (RN-09, RN-10): com [StatusFilter.All], o status do resumo é
 * [ReferralStatus.VALID]; com um status filtrado, é esse status. A soma é em centavos (RN-14).
 */
internal class CalculateReferralsSummaryUseCase {

    operator fun invoke(slice: List<Referral>, statusFilter: StatusFilter): ReferralsSummary {
        val summaryStatus = when (statusFilter) {
            StatusFilter.All -> ReferralStatus.VALID
            is StatusFilter.Only -> statusFilter.status
        }
        val matching = slice.filter { it.status == summaryStatus }
        return ReferralsSummary(
            status = summaryStatus,
            count = matching.size,
            total = matching.fold(Money.ZERO) { total, referral -> total + referral.amount },
        )
    }
}
