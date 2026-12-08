package dev.mathvicente.referrals.presentation.format

import dev.mathvicente.referrals.domain.Money

/**
 * O formatador de dinheiro: transforma um [Money] em texto em real (BRL), pelo locale do aparelho
 * (RN-15, RF-19, ADR-0003).
 * Serve para que o símbolo, o separador e as casas sigam o aparelho, sem regra de formato no código comum.
 * Os ViewModels recebem o formatador pelo construtor e chamam [format] para cada valor da tela.
 *
 * Regras:
 * - As implementações são nativas, em `androidMain` e `iosMain`.
 * - A máscara de valor oculto é da UI, e não daqui: o texto formatado é sempre o valor real.
 */
internal interface MoneyFormatter {
    fun format(money: Money): String
}
