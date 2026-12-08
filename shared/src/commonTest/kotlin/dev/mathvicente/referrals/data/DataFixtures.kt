package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.ReferralsLoad

/** Fonte falsa, escrita à mão (ADR-0004). Devolve [text] ou lança [failure], e conta as leituras. */
class FakeReferralsDataSource(
    var text: String = "[]",
    var failure: Throwable? = null,
) : ReferralsDataSource {

    var reads: Int = 0
        private set

    override suspend fun read(): String {
        reads++
        failure?.let { throw it }
        return text
    }
}

/** Os campos do item válido de base, como fragmentos JSON crus. */
private val BASE_ITEM: Map<String, String> = linkedMapOf(
    "id" to "\"ind_001\"",
    "name" to "\"Ana\"",
    "product" to "\"T3 Ton Max\"",
    "channel" to "\"REFERRAL_LINK\"",
    "paymentMethod" to "\"BOLETO\"",
    "amount" to "310.0",
    "status" to "\"VALID\"",
    "createdAt" to "\"2026-03-12T14:42:10Z\"",
)

/**
 * Um item JSON válido, com [overrides] aplicados. Cada valor é um fragmento JSON cru
 * (`"\"x\""`, `"null"`, `"-1"`); um valor `null` remove o campo.
 */
fun itemJson(vararg overrides: Pair<String, String?>): String {
    val fields = BASE_ITEM.toMutableMap<String, String?>()
    overrides.forEach { (key, value) -> fields[key] = value }
    return fields.entries
        .filter { it.value != null }
        .joinToString(prefix = "{", postfix = "}") { "\"${it.key}\":${it.value}" }
}

/** Uma lista JSON com os [items]. */
fun listJson(vararg items: String): String = items.joinToString(prefix = "[", postfix = "]")

/** Lê [json] pelo repositório real, com a fonte falsa. */
suspend fun loadFrom(json: String): ReferralsLoad =
    ReferralsRepositoryImpl(FakeReferralsDataSource(json)).getReferrals()
