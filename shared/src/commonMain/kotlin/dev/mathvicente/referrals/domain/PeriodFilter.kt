package dev.mathvicente.referrals.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * As opções do filtro de período (RN-05). O filtro limita o recorte às indicações criadas no período.
 * Use [rangeFor] com o "hoje" do `ReferralCalendar` para saber as datas do período.
 *
 * Regras:
 * - O padrão é [ALL_TIME] (RN-08).
 */
internal enum class PeriodFilter {
    ALL_TIME,
    CURRENT_MONTH,
    PREVIOUS_MONTH,
    LAST_30_DAYS,
    LAST_90_DAYS,
    LAST_180_DAYS;

    /**
     * Calcula as datas do período: o intervalo `[início, fim)` em datas locais, a partir de [today] (RN-06).
     * O `FilterReferralsUseCase` chama com `calendar.today()` e testa a data local de cada indicação.
     *
     * Regras:
     * - Devolve `null` em [ALL_TIME], que não tem limite.
     * - Os meses vão do dia 1 até o dia 1 do mês seguinte, exclusivo.
     * - Os últimos N dias contam hoje e terminam amanhã, exclusivo.
     */
    fun rangeFor(today: LocalDate): DateInterval? {
        val firstOfMonth = LocalDate(today.year, today.month, 1)
        val tomorrow = today.plus(1, DateTimeUnit.DAY)
        return when (this) {
            ALL_TIME -> null
            CURRENT_MONTH -> DateInterval(firstOfMonth, firstOfMonth.plus(1, DateTimeUnit.MONTH))
            PREVIOUS_MONTH -> DateInterval(firstOfMonth.minus(1, DateTimeUnit.MONTH), firstOfMonth)
            LAST_30_DAYS -> lastDays(30, today, tomorrow)
            LAST_90_DAYS -> lastDays(90, today, tomorrow)
            LAST_180_DAYS -> lastDays(180, today, tomorrow)
        }
    }

    private fun lastDays(days: Int, today: LocalDate, tomorrow: LocalDate): DateInterval =
        DateInterval(today.minus(days - 1, DateTimeUnit.DAY), tomorrow)
}
