package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralsRepository

/** Busca uma indicação pelo [id][invoke], para o detalhe. Devolve `null` se ela não existe. O `ReferralDetailViewModel` chama. */
internal class GetReferralByIdUseCase(private val repository: ReferralsRepository) {
    suspend operator fun invoke(id: String): Referral? = repository.getReferral(id)
}
