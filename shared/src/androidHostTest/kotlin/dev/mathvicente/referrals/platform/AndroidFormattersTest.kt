package dev.mathvicente.referrals.platform

import dev.mathvicente.referrals.presentation.FormatterCases
import dev.mathvicente.referrals.presentation.normalizeSpaces
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class AndroidFormattersTest {

    private fun locale(tag: String): () -> Locale = { Locale.forLanguageTag(tag) }

    /** CA-36 (RN-15): `Money(366000)` é "R$ 3.660,00" em pt-BR e "R$3,660.00" em en-US. */
    @Test
    fun givenMoney366000_whenFormattingInPtBrAndEnUs_thenMatchesLocaleText() {
        for (case in FormatterCases.money) {
            val text = AndroidMoneyFormatter(locale(case.localeTag)).format(case.input)
            assertEquals(case.expected, normalizeSpaces(text), case.localeTag)
        }
    }

    /** CA-37 (RF-19): 12/03/2026 é "12 de março de 2026" em pt-BR e "March 12, 2026" em en-US. */
    @Test
    fun givenMarch12_2026_whenFormattingLongDateInPtBrAndEnUs_thenMatchesLocaleText() {
        for (case in FormatterCases.longDate) {
            val text = AndroidDateFormatter(locale(case.localeTag)).formatLongDate(case.input)
            assertEquals(case.expected, normalizeSpaces(text), case.localeTag)
        }
    }

    /** UI-002: a data e a hora curtas do detalhe, em pt-BR e en-US. */
    @Test
    fun givenMarch12At1142_whenFormattingShortDateAndTime_thenMatchesLocaleText() {
        for (case in FormatterCases.shortDate) {
            val text = AndroidDateFormatter(locale(case.localeTag)).formatShortDate(case.input)
            assertEquals(case.expected, normalizeSpaces(text), case.localeTag)
        }
        for (case in FormatterCases.shortTime) {
            val text = AndroidDateFormatter(locale(case.localeTag)).formatShortTime(case.input)
            assertEquals(case.expected, normalizeSpaces(text), case.localeTag)
        }
    }
}
