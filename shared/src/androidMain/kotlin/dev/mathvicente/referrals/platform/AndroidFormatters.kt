package dev.mathvicente.referrals.platform

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalTime

/**
 * O formatador de dinheiro do Android: mostra um [Money] em BRL pelo locale do aparelho, com `NumberFormat`
 * (system-design, Plataforma). O `AppContainer` o recebe da fábrica do Android, e os ViewModels chamam [format].
 *
 * Regras:
 * - Os centavos viram `BigDecimal` com escala 2, sem ponto flutuante (RN-14).
 * - O locale é lido a cada chamada, então uma troca de idioma vale na próxima formatação. O teste injeta o locale.
 */
internal class AndroidMoneyFormatter(
    private val localeProvider: () -> Locale = { Locale.getDefault() },
) : MoneyFormatter {

    override fun format(money: Money): String =
        NumberFormat.getCurrencyInstance(localeProvider())
            .apply { currency = BRL }
            .format(BigDecimal.valueOf(money.cents, 2))

    private companion object {
        val BRL: Currency = Currency.getInstance("BRL")
    }
}

/**
 * O formatador de data do Android: mostra datas e horas locais pelo locale do aparelho, com `DateTimeFormatter`.
 * Os ViewModels chamam com a data local que veio do `ReferralCalendar`.
 *
 * Regras:
 * - Não converte fuso: a entrada já é local.
 */
internal class AndroidDateFormatter(
    private val localeProvider: () -> Locale = { Locale.getDefault() },
) : DateFormatter {

    override fun formatLongDate(date: LocalDate): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(localeProvider()).format(date.toJavaLocalDate())

    override fun formatShortDate(date: LocalDate): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(localeProvider()).format(date.toJavaLocalDate())

    override fun formatShortTime(time: LocalTime): String =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(localeProvider()).format(time.toJavaLocalTime())
}
