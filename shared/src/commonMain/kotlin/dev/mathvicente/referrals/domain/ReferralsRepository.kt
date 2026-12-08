package dev.mathvicente.referrals.domain

/** A fonte das indicações para o domínio (data-source.md). */
internal interface ReferralsRepository {

    /** Lê as indicações. Lança [ReferralsUnavailableException] se a fonte ou o JSON falhar. */
    suspend fun getReferrals(): ReferralsLoad

    /** A indicação com este [id], ou `null` se ela não existe. */
    suspend fun getReferral(id: String): Referral?
}
