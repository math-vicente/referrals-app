package dev.mathvicente.referrals.domain

import kotlin.time.Instant

/**
 * Uma indicação do parceiro, já validada pelo contrato da data-source.md.
 * [name] é `null` quando o nome veio ausente ou em branco; a UI mostra "Nome não informado".
 * [product] é `null` quando o produto veio ausente ou em branco; a linha do produto some.
 * [createdAt] é um instante em UTC; a data local vem só de [ReferralCalendar] (RN-03).
 */
internal data class Referral(
    val id: String,
    val name: String?,
    val product: String?,
    val channel: ReferralChannel,
    val paymentMethod: PaymentMethod,
    val amount: Money,
    val status: ReferralStatus,
    val createdAt: Instant,
)
