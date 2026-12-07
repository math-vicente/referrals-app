package dev.mathvicente.referrals.domain.usecase

import dev.mathvicente.referrals.domain.FakeReferralsRepository
import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import dev.mathvicente.referrals.domain.referral
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class RepositoryUseCasesTest {

    /** Contrato da data-source.md: devolve a leitura do repositório e repassa a falha de leitura. */
    @Test
    fun givenRepository_whenGettingReferrals_thenReturnsRepositoryLoad() = runTest {
        val load = ReferralsLoad(listOf(referral("ind_001")), discardedCount = 2)
        val repository = FakeReferralsRepository(load)
        val getReferrals = GetReferralsUseCase(repository)

        assertEquals(load, getReferrals())

        repository.failure = ReferralsUnavailableException()
        assertFailsWith<ReferralsUnavailableException> { getReferrals() }
        assertEquals(2, repository.getReferralsCalls)
    }

    /** Contrato da data-source.md: busca pelo id e devolve null quando ele não existe. Apoia CA-51 (passo 6). */
    @Test
    fun givenRepository_whenGettingReferralById_thenReturnsMatchOrNull() = runTest {
        val target = referral("ind_002")
        val repository = FakeReferralsRepository(ReferralsLoad(listOf(referral("ind_001"), target), 0))
        val getById = GetReferralByIdUseCase(repository)

        assertEquals(target, getById("ind_002"))
        assertNull(getById("ind_999"))
    }
}
