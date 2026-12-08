package dev.mathvicente.referrals.presentation.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Formata datas e horas locais pelo locale do aparelho (RF-19, ADR-0003). As implementações são nativas.
 * A entrada já é local, vinda de `ReferralCalendar`: o formatador nunca converte fuso.
 */
internal interface DateFormatter {

    /** A data por extenso do cabeçalho do dia: pt-BR "12 de março de 2026", en-US "March 12, 2026" (CA-37). */
    fun formatLongDate(date: LocalDate): String

    /** A data curta do detalhe: pt-BR "12/03/2026" (UI-002). */
    fun formatShortDate(date: LocalDate): String

    /** A hora curta do detalhe: pt-BR "11:42" (UI-002). */
    fun formatShortTime(time: LocalTime): String
}
