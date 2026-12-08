package dev.mathvicente.referrals.domain

import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * Repositório falso, escrito à mão (ADR-0004). Devolve [load] ou lança [failure], depois de [latency].
 * [getReferralFailure] faz a busca do detalhe lançar, como uma releitura que falha.
 */
internal class FakeReferralsRepository(
    var load: ReferralsLoad = ReferralsLoad(emptyList(), discardedCount = 0),
    var failure: Throwable? = null,
    var latency: Duration = Duration.ZERO,
    var getReferralFailure: Throwable? = null,
) : ReferralsRepository {

    var getReferralsCalls: Int = 0
        private set

    var getReferralCalls: Int = 0
        private set

    override suspend fun getReferrals(): ReferralsLoad {
        getReferralsCalls++
        if (latency > Duration.ZERO) delay(latency)
        failure?.let { throw it }
        return load
    }

    override suspend fun getReferral(id: String): Referral? {
        getReferralCalls++
        getReferralFailure?.let { throw it }
        return load.referrals.firstOrNull { it.id == id }
    }
}
