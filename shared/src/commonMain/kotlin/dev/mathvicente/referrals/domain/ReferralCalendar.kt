package dev.mathvicente.referrals.domain

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

/**
 * O calendário da feature: diz qual é o dia de hoje e converte um instante em data local.
 * Serve para que "hoje", o dia de cada indicação e os períodos usem sempre o mesmo relógio e o mesmo fuso.
 * Os use cases recebem o calendário no construtor e chamam [today], [localDate] ou [localDateTime].
 *
 * Regras:
 * - É o único lugar que conhece o relógio e o fuso (RN-03, ADR-0003).
 * - O `AppContainer` injeta o relógio e o fuso. Os testes usam um relógio fixo.
 */
internal class ReferralCalendar(
    private val clock: Clock,
    private val timeZone: TimeZone,
) {
    /** Hoje: a data local do relógio injetado, no fuso injetado. Os filtros e a missão do dia partem deste dia. */
    fun today(): LocalDate = clock.todayIn(timeZone)

    /** A data local de um instante, no fuso injetado. Decide o grupo do dia e o período de cada indicação. */
    fun localDate(instant: Instant): LocalDate = localDateTime(instant).date

    /** A data e a hora locais de um instante, no fuso injetado. O detalhe mostra a hora (RF-31). */
    fun localDateTime(instant: Instant): LocalDateTime = instant.toLocalDateTime(timeZone)
}
