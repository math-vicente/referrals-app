package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralsRepository

/** Busca uma indicação pelo [id][invoke]; devolve `null` se ela não existe. */
internal class GetReferralByIdUseCase(private val repository: ReferralsRepository) {
    suspend operator fun invoke(id: String): Referral? = repository.getReferral(id)
}
