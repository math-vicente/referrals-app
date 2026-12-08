package dev.mathvicente.referrals.platform

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.presentation.format.DateFormatter
import dev.mathvicente.referrals.presentation.format.MoneyFormatter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSDateFormatterStyle
import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSLocale
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.timeZoneForSecondsFromGMT

/**
 * O formatador de dinheiro do iOS: mostra um [Money] em BRL pelo locale do aparelho, com `NSNumberFormatter`
 * (system-design, Plataforma). O `AppContainer` o recebe da fábrica do iOS, e os ViewModels chamam [format].
 *
 * Regras:
 * - Os centavos viram `NSDecimalNumber` com expoente −2, sem ponto flutuante (RN-14).
 * - O locale é lido a cada chamada, então uma troca de idioma vale na próxima formatação. O teste injeta o locale.
 */
internal class IosMoneyFormatter(
    private val localeProvider: () -> NSLocale = { NSLocale.currentLocale },
) : MoneyFormatter {

    override fun format(money: Money): String {
        val formatter = NSNumberFormatter().apply {
            numberStyle = NSNumberFormatterCurrencyStyle
            locale = localeProvider()
            currencyCode = "BRL"
        }
        val negative = money.cents < 0
        val magnitude = if (negative) -money.cents else money.cents
        val number = NSDecimalNumber(mantissa = magnitude.toULong(), exponent = -2, isNegative = negative)
        return requireNotNull(formatter.stringFromNumber(number)) { "NSNumberFormatter não formatou $money" }
    }
}

/**
 * O formatador de data do iOS: mostra datas e horas locais pelo locale do aparelho, com `NSDateFormatter`.
 * Os ViewModels chamam com a data local que veio do `ReferralCalendar`.
 *
 * Regras:
 * - O `NSDateFormatter` só formata um `NSDate`, que é um instante. A data local vira um `NSDate` por um
 *   calendário gregoriano em UTC.
 * - O formatador também usa UTC, então a conversão volta à mesma data e hora.
 * - O fuso do aparelho nunca entra, porque a entrada já é local (ADR-0003).
 */
internal class IosDateFormatter(
    private val localeProvider: () -> NSLocale = { NSLocale.currentLocale },
) : DateFormatter {

    override fun formatLongDate(date: LocalDate): String =
        format(dateOf(date.year, date.month.number, date.day), NSDateFormatterLongStyle, NSDateFormatterNoStyle)

    override fun formatShortDate(date: LocalDate): String =
        format(dateOf(date.year, date.month.number, date.day), NSDateFormatterShortStyle, NSDateFormatterNoStyle)

    override fun formatShortTime(time: LocalTime): String =
        format(
            dateOf(REFERENCE_YEAR, 1, 1, time.hour, time.minute, time.second),
            NSDateFormatterNoStyle,
            NSDateFormatterShortStyle,
        )

    private fun format(date: NSDate, dateStyle: NSDateFormatterStyle, timeStyle: NSDateFormatterStyle): String =
        NSDateFormatter().apply {
            this.dateStyle = dateStyle
            this.timeStyle = timeStyle
            locale = localeProvider()
            timeZone = UTC
        }.stringFromDate(date)

    private fun dateOf(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): NSDate {
        val components = NSDateComponents().apply {
            this.year = year.toLong()
            this.month = month.toLong()
            this.day = day.toLong()
            this.hour = hour.toLong()
            this.minute = minute.toLong()
            this.second = second.toLong()
        }
        return requireNotNull(gregorianUtc().dateFromComponents(components)) { "data inválida: $components" }
    }

    private fun gregorianUtc(): NSCalendar =
        requireNotNull(NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)).apply { timeZone = UTC }

    private companion object {
        val UTC: NSTimeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)

        /**
         * O ano da data montada só para formatar a hora. O `NSDateFormatter` precisa de uma data completa, mas
         * mostra só a hora, então um ano qualquer serve. Em UTC não há horário de verão: nenhuma hora pula nem
         * se repete.
         */
        const val REFERENCE_YEAR = 2001
    }
}
