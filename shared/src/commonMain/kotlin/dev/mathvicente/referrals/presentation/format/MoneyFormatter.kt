package dev.mathvicente.referrals.presentation.format

import dev.mathvicente.referrals.domain.Money

/**
 * Formata um valor em real (BRL) pelo locale do aparelho (RN-15, RF-19, ADR-0003).
 * As implementações são nativas, em `androidMain` e `iosMain`. A máscara de valor oculto é da UI, e não daqui.
 */
internal interface MoneyFormatter {
    fun format(money: Money): String
}
