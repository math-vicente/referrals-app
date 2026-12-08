package dev.mathvicente.referrals.domain

/**
 * O resultado de uma leitura do arquivo: as indicações válidas pelo contrato e quantos itens foram descartados.
 * O repositório devolve este resultado. O `ReferralsViewModel` usa [referrals] na tela e os contadores no evento.
 */
internal data class ReferralsLoad(
    val referrals: List<Referral>,
    val discardedCount: Int,
) {
    /**
     * Quantas indicações têm status, canal ou forma de pagamento [UNKNOWN][ReferralStatus.UNKNOWN] (analytics.md).
     * Vai no evento `referrals_screen_viewed`. Cada indicação conta uma só vez.
     */
    val unknownCount: Int
        get() = referrals.count {
            it.status == ReferralStatus.UNKNOWN ||
                it.channel == ReferralChannel.UNKNOWN ||
                it.paymentMethod == PaymentMethod.UNKNOWN
        }
}
