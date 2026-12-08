package dev.mathvicente.referrals.domain

/** Forma de pagamento. Um valor fora do contrato vira [UNKNOWN] (data-source.md). */
internal enum class PaymentMethod {
    BOLETO,
    CARD,
    UNKNOWN,
}
