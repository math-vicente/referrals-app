package dev.mathvicente.referrals.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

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
}
