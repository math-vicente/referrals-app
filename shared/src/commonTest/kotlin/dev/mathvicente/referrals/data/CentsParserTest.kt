package dev.mathvicente.referrals.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CentsParserTest {

    private fun assertCents(expected: Map<String, Long>) =
        expected.forEach { (text, cents) -> assertEquals(cents, parseCents(text), "texto \"$text\"") }

    private fun assertRejected(texts: List<String>) =
        texts.forEach { assertNull(parseCents(it), "texto \"$it\"") }

    /** RN-14 (data-source.md, `amount`): o texto decimal vira centavos exatos, sem ponto flutuante. */
    @Test
    fun givenDecimalText_whenParsingCents_thenReturnsExactCents() = assertCents(
        mapOf("310" to 31_000, "310.0" to 31_000, "310.5" to 31_050, "0.01" to 1, "2200.0" to 220_000, "0" to 0),
    )

    /** RN-14: com mais de 2 casas, o arredondamento é HALF_UP pelo primeiro dígito descartado. */
    @Test
    fun givenMoreThanTwoDecimals_whenParsingCents_thenRoundsHalfUp() = assertCents(
        mapOf("310.005" to 31_001, "310.004" to 31_000, "0.125" to 13, "0.004999" to 0, "0.995" to 100),
    )

    /** RN-14: o expoente é número JSON válido e também é convertido de forma exata. */
    @Test
    fun givenExponentText_whenParsingCents_thenReturnsExactCents() = assertCents(
        mapOf("1e2" to 10_000, "1.5E1" to 1_500, "1.0E7" to 1_000_000_000, "5e-3" to 1, "1e-3" to 0),
    )

    /** data-source.md (`amount` negativo descarta): `-0` é zero, não é negativo, e é aceito. */
    @Test
    fun givenNegativeZero_whenParsingCents_thenReturnsZero() = assertCents(
        mapOf("-0" to 0, "-0.0" to 0, "-0e3" to 0),
    )

    /** data-source.md: um negativo descarta o item, mesmo que arredonde para zero. */
    @Test
    fun givenNegativeText_whenParsingCents_thenReturnsNull() = assertRejected(
        listOf("-1", "-0.01", "-0.001"),
    )

    /** data-source.md: um texto que não é número JSON descarta o item. */
    @Test
    fun givenInvalidText_whenParsingCents_thenReturnsNull() = assertRejected(
        listOf("", "abc", "1.", ".5", "01", "+1", "1e", "NaN", "null", "true", " 1", "1,5"),
    )

    /** RN-14: um valor que não cabe em centavos `Long` descarta o item, em vez de estourar. */
    @Test
    fun givenOverflowingText_whenParsingCents_thenReturnsNull() = assertRejected(
        listOf("1e400", "92233720368547758.08", "1e9999999999999"),
    )
}
