package dev.mathvicente.referrals.domain

/**
 * O status: a situação atual da indicação (RN-01). Decide a tag, o filtro de status, o resumo e a fase.
 *
 * Regras:
 * - Um código fora da lista vira [UNKNOWN], mostrado como "Em atualização" (RN-02).
 */
internal enum class ReferralStatus {
    VALID,
    PENDING,
    IN_REVIEW,
    REVERSED,
    INVALID,
    UNKNOWN,
}
