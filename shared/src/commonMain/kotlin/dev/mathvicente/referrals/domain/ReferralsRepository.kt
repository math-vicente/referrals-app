package dev.mathvicente.referrals.domain

/**
 * A fonte das indicações para o domínio (data-source.md). Esconde de onde vêm os dados: o domínio não sabe
 * que é um arquivo JSON. Os use cases chamam esta interface. A implementação é o `ReferralsRepositoryImpl`.
 */
internal interface ReferralsRepository {

    /** Lê as indicações. A lista usa na abertura e em "Tentar novamente". Lança [ReferralsUnavailableException] se a fonte ou o JSON falhar. */
    suspend fun getReferrals(): ReferralsLoad

    /** Busca a indicação com este [id], para o detalhe. Devolve `null` se ela não existe. */
    suspend fun getReferral(id: String): Referral?
}
