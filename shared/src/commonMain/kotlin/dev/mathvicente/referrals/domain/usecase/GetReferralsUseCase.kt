package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsRepository

/** Lê as indicações, para a lista. O `ReferralsViewModel` chama na abertura e em "Tentar novamente". Lança `ReferralsUnavailableException` se a fonte falhar (data-source.md). */
internal class GetReferralsUseCase(private val repository: ReferralsRepository) {
    suspend operator fun invoke(): ReferralsLoad = repository.getReferrals()
}
