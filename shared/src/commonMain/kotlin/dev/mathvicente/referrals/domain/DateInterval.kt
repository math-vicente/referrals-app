package dev.mathvicente.referrals.domain

import kotlinx.datetime.LocalDate

/**
 * Um intervalo de datas locais, `[start, endExclusive)`. É o limite de um período do filtro.
 * O [PeriodFilter.rangeFor] cria o intervalo, e o filtro testa uma data com `data in intervalo`.
 *
 * Regras:
 * - O início entra, e o fim fica fora (RN-06).
 */
internal data class DateInterval(
    val start: LocalDate,
    val endExclusive: LocalDate,
) {
    operator fun contains(date: LocalDate): Boolean = date >= start && date < endExclusive
}
