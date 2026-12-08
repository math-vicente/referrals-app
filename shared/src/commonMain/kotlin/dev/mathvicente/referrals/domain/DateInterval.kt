package dev.mathvicente.referrals.domain

import kotlinx.datetime.LocalDate

/** Intervalo de datas locais `[start, endExclusive)`: o início entra, e o fim fica fora (RN-06). */
internal data class DateInterval(
    val start: LocalDate,
    val endExclusive: LocalDate,
) {
    operator fun contains(date: LocalDate): Boolean = date >= start && date < endExclusive
}
