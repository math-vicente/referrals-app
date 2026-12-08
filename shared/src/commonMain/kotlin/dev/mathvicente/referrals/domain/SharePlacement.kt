package dev.mathvicente.referrals.domain

/**
 * Os 4 lugares que compartilham o link do parceiro (RN-20). Serve para medir qual botão o parceiro usa.
 * A UI passa o lugar ao tocar no botão, e o valor vira a propriedade `placement` do evento (analytics.md).
 */
internal enum class SharePlacement {
    DAILY_MISSION,
    EMPTY_STATE,
    ERROR_STATE,
    DETAIL,
}
