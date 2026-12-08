package dev.mathvicente.referrals.domain

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

/**
 * O único lugar que conhece o relógio e o fuso (RN-03, ADR-0003).
 * O `AppContainer` injeta o relógio e o fuso; os testes usam um relógio fixo.
 */
internal class ReferralCalendar(
    private val clock: Clock,
    private val timeZone: TimeZone,
) {
    /** Hoje: a data local do relógio injetado, no fuso injetado. */
    fun today(): LocalDate = clock.todayIn(timeZone)

    /** A data local de um instante, no fuso injetado. */
    fun localDate(instant: Instant): LocalDate = localDateTime(instant).date

    /** A data e a hora locais de um instante, no fuso injetado. O detalhe mostra a hora (RF-31). */
    fun localDateTime(instant: Instant): LocalDateTime = instant.toLocalDateTime(timeZone)
}
