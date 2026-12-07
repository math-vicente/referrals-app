package dev.mathvicente.referrals.domain

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

/** Relógio fixo, escrito à mão, para testes determinísticos (ADR-0004). */
class FixedClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}

val SaoPaulo: TimeZone = TimeZone.of("America/Sao_Paulo")

/** 12/03/2026 às 12:00 em São Paulo: o "hoje" padrão dos testes. */
const val TODAY_NOON = "2026-03-12T15:00:00Z"

fun calendarAt(instant: String = TODAY_NOON): ReferralCalendar =
    ReferralCalendar(FixedClock(Instant.parse(instant)), SaoPaulo)

fun referral(
    id: String,
    createdAt: String = "2026-03-12T14:00:00Z",
    status: ReferralStatus = ReferralStatus.VALID,
    cents: Long = 10_000,
    channel: ReferralChannel = ReferralChannel.REFERRAL_LINK,
    paymentMethod: PaymentMethod = PaymentMethod.BOLETO,
): Referral = Referral(
    id = id,
    name = "Cliente $id",
    product = "T3 Ton Max",
    channel = channel,
    paymentMethod = paymentMethod,
    amount = Money(cents),
    status = status,
    createdAt = Instant.parse(createdAt),
)
