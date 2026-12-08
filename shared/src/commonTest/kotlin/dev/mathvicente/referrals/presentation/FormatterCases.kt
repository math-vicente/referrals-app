package dev.mathvicente.referrals.presentation

import dev.mathvicente.referrals.domain.Money
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Um caso de formatador: o locale BCP 47 (`pt-BR`), a entrada e o texto esperado, com espaço comum.
 * Compare o [expected] com a saída depois de [normalizeSpaces].
 */
internal data class FormatterCase<T>(val localeTag: String, val input: T, val expected: String)

/**
 * A tabela única dos casos dos formatadores nativos (ADR-0004). Cada lista é uma função do formatador.
 * O `androidHostTest` e o `iosTest` leem estes mesmos casos. Por isso, as duas plataformas são provadas com
 * os mesmos números.
 */
internal object FormatterCases {

    /** CA-36. */
    val money: List<FormatterCase<Money>> = listOf(
        FormatterCase("pt-BR", Money(366_000), "R$ 3.660,00"),
        FormatterCase("en-US", Money(366_000), "R$3,660.00"),
    )

    /** CA-37. */
    val longDate: List<FormatterCase<LocalDate>> = listOf(
        FormatterCase("pt-BR", LocalDate(2026, 3, 12), "12 de março de 2026"),
        FormatterCase("en-US", LocalDate(2026, 3, 12), "March 12, 2026"),
    )

    /** UI-002 e verification 1.12: a data curta do detalhe. */
    val shortDate: List<FormatterCase<LocalDate>> = listOf(
        FormatterCase("pt-BR", LocalDate(2026, 3, 12), "12/03/2026"),
        FormatterCase("en-US", LocalDate(2026, 3, 12), "3/12/26"),
    )

    /** UI-002 e verification 1.12: a hora curta do detalhe. */
    val shortTime: List<FormatterCase<LocalTime>> = listOf(
        FormatterCase("pt-BR", LocalTime(11, 42), "11:42"),
        FormatterCase("en-US", LocalTime(11, 42), "11:42 AM"),
    )
}

/**
 * Troca os espaços especiais dos formatadores nativos por um espaço comum, antes de comparar.
 *
 * Regras:
 * - Os formatadores nativos usam espaço não separável (U+00A0), espaço estreito não separável (U+202F)
 *   ou espaço fino (U+2009), conforme a versão dos dados de locale.
 * - O teste troca esses espaços por um espaço comum e compara o resto de forma exata.
 */
internal fun normalizeSpaces(text: String): String =
    text.replace(' ', ' ').replace(' ', ' ').replace(' ', ' ')
