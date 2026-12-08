package dev.mathvicente.referrals.domain

/** Canal da indicação. Um valor fora do contrato vira [UNKNOWN], "Outro canal" (data-source.md). */
internal enum class ReferralChannel {
    REFERRAL_LINK,
    READY_DELIVERY,
    TON_IN_HAND,
    UNKNOWN,
}
