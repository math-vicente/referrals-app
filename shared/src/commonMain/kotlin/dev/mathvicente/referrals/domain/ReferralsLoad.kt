package dev.mathvicente.referrals.domain

/** O resultado de uma leitura: as indicações válidas pelo contrato e quantos itens foram descartados. */
internal data class ReferralsLoad(
    val referrals: List<Referral>,
    val discardedCount: Int,
) {
    /** Indicações com status, canal ou forma de pagamento [UNKNOWN][ReferralStatus.UNKNOWN] (analytics.md). */
    val unknownCount: Int
        get() = referrals.count {
            it.status == ReferralStatus.UNKNOWN ||
                it.channel == ReferralChannel.UNKNOWN ||
                it.paymentMethod == PaymentMethod.UNKNOWN
        }
}
