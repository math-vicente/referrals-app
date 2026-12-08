package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.Money
import dev.mathvicente.referrals.domain.PaymentMethod
import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralChannel
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.domain.ReferralsLoad
import kotlin.time.Instant
import kotlinx.serialization.json.JsonNull

/**
 * O tradutor do JSON para o domínio. Aplica o contrato da data-source.md: cada item vira uma [Referral] ou é
 * descartado. O repositório chama [map] com todos os itens de uma leitura.
 *
 * Regras:
 * - Nunca lança exceção. Um item ruim é descartado e contado.
 */
internal class ReferralMapper {

    /**
     * Mapeia os itens de uma leitura e devolve as indicações válidas e o total de descartes.
     *
     * Regras:
     * - Mantém a ordem do arquivo.
     * - Um `null` é um item que não pôde ser decodificado, por exemplo um número no lugar de um objeto.
     *   Ele é descartado.
     * - Um `id` repetido mantém o primeiro item válido.
     * - Cada item descartado conta em [ReferralsLoad.discardedCount].
     */
    fun map(items: List<ReferralDto?>): ReferralsLoad {
        val seenIds = mutableSetOf<String>()
        val referrals = mutableListOf<Referral>()
        var discardedCount = 0
        for (item in items) {
            val referral = item?.let(::toReferral)
            if (referral != null && seenIds.add(referral.id)) {
                referrals += referral
            } else {
                discardedCount++
            }
        }
        return ReferralsLoad(referrals, discardedCount)
    }

    /** Valida um item: devolve a indicação do [dto], ou `null` se o contrato manda descartá-lo. */
    fun toReferral(dto: ReferralDto): Referral? {
        val id = dto.id?.takeIf { it.isNotBlank() } ?: return null
        val amount = dto.amount
            ?.takeIf { it !is JsonNull && !it.isString }
            ?.let { parseCents(it.content) }
            ?: return null
        val createdAt = dto.createdAt?.let(::parseInstant) ?: return null
        return Referral(
            id = id,
            name = dto.name?.trim()?.ifBlank { null },
            product = dto.product?.takeIf { it.isNotBlank() },
            channel = enumOrUnknown(dto.channel, ReferralChannel.UNKNOWN),
            paymentMethod = enumOrUnknown(dto.paymentMethod, PaymentMethod.UNKNOWN),
            amount = Money(amount),
            status = enumOrUnknown(dto.status, ReferralStatus.UNKNOWN),
            createdAt = createdAt,
        )
    }

    private fun parseInstant(text: String): Instant? =
        try {
            Instant.parse(text)
        } catch (_: IllegalArgumentException) {
            null
        }

    /**
     * Lê o código de um enum do JSON, como `"pending"` ou `" CARD "`. Serve ao status, ao canal e à forma de pagamento.
     * Compara sem diferenciar maiúsculas, depois de remover os espaços das pontas. Outro valor, ou a ausência,
     * vira [unknown].
     */
    private inline fun <reified E : Enum<E>> enumOrUnknown(raw: String?, unknown: E): E {
        val code = raw?.trim()?.uppercase() ?: return unknown
        return enumValues<E>().firstOrNull { it.name == code } ?: unknown
    }
}
