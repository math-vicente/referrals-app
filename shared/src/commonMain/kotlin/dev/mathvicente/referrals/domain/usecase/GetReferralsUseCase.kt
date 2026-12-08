package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsRepository

/** Lê as indicações. Lança `ReferralsUnavailableException` se a fonte falhar (data-source.md). */
internal class GetReferralsUseCase(private val repository: ReferralsRepository) {
    suspend operator fun invoke(): ReferralsLoad = repository.getReferrals()
}
