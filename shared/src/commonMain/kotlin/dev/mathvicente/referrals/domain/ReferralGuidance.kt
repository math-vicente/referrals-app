package dev.mathvicente.referrals.domain

/**
 * A fase da indicação, mostrada no detalhe (RN-18): o que o status significa e o que o parceiro pode fazer.
 * Use [of] com o status da indicação. [hasResendAction] diz se o detalhe mostra o botão de reenvio.
 *
 * Regras:
 * - Só a fase de [ReferralStatus.PENDING] tem ação (RN-19).
 * - O texto de cada fase fica no `strings.xml`, mapeado pela UI.
 */
internal enum class ReferralGuidance(val hasResendAction: Boolean) {
    COMMISSION_CONFIRMED(hasResendAction = false),
    AWAITING_CUSTOMER(hasResendAction = true),
    UNDER_REVIEW(hasResendAction = false),
    SALE_REVERSED(hasResendAction = false),
    CRITERIA_NOT_MET(hasResendAction = false),
    STATUS_UPDATING(hasResendAction = false);

    companion object {
        /** Devolve a fase de um [status]. A fase depende só do status: a forma de pagamento não muda o texto (RF-32). */
        fun of(status: ReferralStatus): ReferralGuidance = when (status) {
            ReferralStatus.VALID -> COMMISSION_CONFIRMED
            ReferralStatus.PENDING -> AWAITING_CUSTOMER
            ReferralStatus.IN_REVIEW -> UNDER_REVIEW
            ReferralStatus.REVERSED -> SALE_REVERSED
            ReferralStatus.INVALID -> CRITERIA_NOT_MET
            ReferralStatus.UNKNOWN -> STATUS_UPDATING
        }
    }
}
