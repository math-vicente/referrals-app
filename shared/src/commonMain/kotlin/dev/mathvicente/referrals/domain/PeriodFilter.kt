package dev.mathvicente.referrals.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Opções do filtro de período (RN-05). O padrão é [ALL_TIME] (RN-08). */
internal enum class PeriodFilter {
    ALL_TIME,
    CURRENT_MONTH,
    PREVIOUS_MONTH,
    LAST_30_DAYS,
    LAST_90_DAYS,
    LAST_180_DAYS;

    /**
     * Intervalo `[início, fim)` em datas locais, a partir de [today] (RN-06).
     * Devolve `null` em [ALL_TIME], que não tem limite.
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
