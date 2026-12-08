package dev.mathvicente.referrals.domain

/**
 * O resumo do recorte: a quantidade e o valor total das indicações com o [status] do resumo (RN-09, RN-10).
 * O `CalculateReferralsSummaryUseCase` calcula o resumo, e o cartão do resumo mostra no topo da tela.
 */
internal data class ReferralsSummary(
    val status: ReferralStatus,
    val count: Int,
    val total: Money,
)
