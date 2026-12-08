package dev.mathvicente.referrals.presentation.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * O formatador de datas e horas locais, pelo locale do aparelho (RF-19, ADR-0003).
 * Serve para que a data siga o idioma e o formato do aparelho, sem regra de formato no código comum.
 * Os ViewModels recebem o formatador pelo construtor e passam a data local que vem de `ReferralCalendar`.
 *
 * Regras:
 * - As implementações são nativas: `AndroidDateFormatter` e `IosDateFormatter`.
 * - A entrada já é local, vinda de `ReferralCalendar`: o formatador nunca converte fuso.
 */
internal interface DateFormatter {

    /**
     * A data por extenso, usada no cabeçalho do grupo do dia.
     * Exemplos: pt-BR "12 de março de 2026" e en-US "March 12, 2026" (CA-37).
     */
    fun formatLongDate(date: LocalDate): String

    /** A data curta, usada no detalhe. Exemplo: pt-BR "12/03/2026" (UI-002). */
    fun formatShortDate(date: LocalDate): String

    /** A hora curta, usada no detalhe. Exemplo: pt-BR "11:42" (UI-002). */
    fun formatShortTime(time: LocalTime): String
}
