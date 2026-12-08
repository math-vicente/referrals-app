package dev.mathvicente.referrals.domain

import kotlin.time.Instant

/**
 * Uma indicação: um cliente indicado pelo parceiro, com valor e status. É o modelo central do domínio.
 * O `ReferralMapper` cria a indicação a partir do JSON, já validada pelo contrato da data-source.md.
 * Os use cases filtram, agrupam e somam a lista de indicações.
 *
 * Regras:
 * - [name] é `null` quando o nome veio ausente ou em branco. A UI mostra "Nome não informado".
 * - [product] é `null` quando o produto veio ausente ou em branco. A linha do produto some.
 * - [createdAt] é um instante em UTC. A data local vem só de [ReferralCalendar] (RN-03).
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
