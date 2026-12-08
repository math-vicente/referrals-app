package dev.mathvicente.referrals.domain

/**
 * O canal: a origem da indicação. A lista e o detalhe mostram o rótulo do canal.
 *
 * Regras:
 * - Um valor fora do contrato vira [UNKNOWN], mostrado como "Outro canal" (data-source.md).
 */
internal enum class ReferralChannel {
    REFERRAL_LINK,
    READY_DELIVERY,
    TON_IN_HAND,
    UNKNOWN,
}
