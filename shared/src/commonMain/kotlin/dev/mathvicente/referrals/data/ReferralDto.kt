package dev.mathvicente.referrals.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/**
 * Um item do `statements.json`, como veio (data-source.md). Todos os campos são opcionais:
 * o [ReferralMapper] decide entre descartar o item e aplicar o padrão.
 * [amount] fica como [JsonPrimitive] para que os centavos saiam do texto original, sem ponto flutuante (RN-14).
 */
@Serializable
internal data class ReferralDto(
    val id: String? = null,
    val name: String? = null,
    val product: String? = null,
    val channel: String? = null,
    val paymentMethod: String? = null,
    val amount: JsonPrimitive? = null,
    val status: String? = null,
    val createdAt: String? = null,
)
