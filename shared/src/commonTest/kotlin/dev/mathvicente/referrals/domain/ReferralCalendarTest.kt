package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

class ReferralCalendarTest {

    /** CA-02 (RN-03): 01:40 em UTC ainda é o dia anterior em São Paulo. */
    @Test
    fun givenSaoPaulo_whenLocalDateOfEarlyUtcInstant_thenPreviousDay() {
        val date = calendarAt().localDate(Instant.parse("2026-03-12T01:40:00Z"))

        assertEquals(LocalDate(2026, 3, 11), date)
    }

    /** CA-05 (RN-03): hoje é a data local do relógio injetado, não a data em UTC. */
    @Test
    fun givenClockAfterUtcMidnight_whenToday_thenLocalDateInSaoPaulo() {
        val today = calendarAt("2026-03-13T02:30:00Z").today()

        assertEquals(LocalDate(2026, 3, 12), today)
    }

    /** RN-03 e RF-31: a data e a hora locais do detalhe vêm do fuso injetado: 14:42 em UTC é 11:42 em São Paulo. */
    @Test
    fun givenSaoPaulo_whenGettingLocalDateTime_thenConvertsFromUtc() {
        val local = calendarAt().localDateTime(Instant.parse("2026-03-12T14:42:10Z"))

        assertEquals(LocalDateTime(2026, 3, 12, 11, 42, 10), local)
    }
}
