package dev.mathvicente.referrals.domain

/** O resumo do recorte: a quantidade e o total das indicações com o [status] do resumo (RN-09, RN-10). */
internal data class ReferralsSummary(
    val status: ReferralStatus,
    val count: Int,
    val total: Money,
)
