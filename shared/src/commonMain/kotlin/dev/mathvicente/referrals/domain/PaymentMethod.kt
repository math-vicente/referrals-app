package dev.mathvicente.referrals.domain

/**
 * A forma de pagamento: como o cliente paga. A lista mostra o ícone, e o leitor de tela lê o nome.
 *
 * Regras:
 * - Um valor fora do contrato vira [UNKNOWN] (data-source.md).
 */
internal enum class PaymentMethod {
    BOLETO,
    CARD,
    UNKNOWN,
}
