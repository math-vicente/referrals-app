package dev.mathvicente.referrals.domain

/** Repositório falso, escrito à mão (ADR-0004). Devolve [load] ou lança [failure]. */
class FakeReferralsRepository(
    var load: ReferralsLoad = ReferralsLoad(emptyList(), discardedCount = 0),
    var failure: Throwable? = null,
) : ReferralsRepository {

    var getReferralsCalls: Int = 0
        private set

    override suspend fun getReferrals(): ReferralsLoad {
        getReferralsCalls++
        failure?.let { throw it }
        return load
    }

    override suspend fun getReferral(id: String): Referral? = load.referrals.firstOrNull { it.id == id }
}
