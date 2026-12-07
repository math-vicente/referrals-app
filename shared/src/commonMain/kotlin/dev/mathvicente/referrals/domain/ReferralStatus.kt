package dev.mathvicente.referrals.domain

/** Status da indicação (RN-01). Um código fora da lista vira [UNKNOWN], "Em atualização" (RN-02). */
enum class ReferralStatus {
    VALID,
    PENDING,
    IN_REVIEW,
    REVERSED,
    INVALID,
    UNKNOWN,
}
