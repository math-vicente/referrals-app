package dev.mathvicente.referrals.data

import dev.mathvicente.referrals.domain.Referral
import dev.mathvicente.referrals.domain.ReferralsLoad
import dev.mathvicente.referrals.domain.ReferralsRepository
import dev.mathvicente.referrals.domain.ReferralsUnavailableException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

/**
 * Lê a fonte, decodifica, mapeia e guarda a última lista em memória (data-source.md).
 * Uma falha de leitura, ou um JSON que não é uma lista, vira [ReferralsUnavailableException].
 * Um item ruim nunca lança: o [mapper] descarta e conta (RN-21).
 * A decodificação e o mapeamento rodam no [parseDispatcher], que vem do `AppContainer`: fora da thread principal
 * no app, e na mesma thread nos testes.
 */
internal class ReferralsRepositoryImpl(
    private val dataSource: ReferralsDataSource,
    private val parseDispatcher: CoroutineDispatcher,
    private val mapper: ReferralMapper = ReferralMapper(),
    private val json: Json = ReferralsJson,
) : ReferralsRepository {

    private var lastReferrals: List<Referral> = emptyList()

    override suspend fun getReferrals(): ReferralsLoad {
        val text = try {
            dataSource.read()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw ReferralsUnavailableException(e)
        }
        val load = withContext(parseDispatcher) { mapper.map(decodeItems(text)) }
        lastReferrals = load.referrals
        return load
    }

    /** Usa a última lista; só relê a fonte se ela estiver vazia. Lança como [getReferrals] se a releitura falhar. */
    override suspend fun getReferral(id: String): Referral? {
        if (lastReferrals.isEmpty()) getReferrals()
        return lastReferrals.firstOrNull { it.id == id }
    }

    private fun decodeItems(text: String): List<ReferralDto?> {
        val root = try {
            json.parseToJsonElement(text)
        } catch (e: IllegalArgumentException) {
            throw ReferralsUnavailableException(e)
        }
        if (root !is JsonArray) throw ReferralsUnavailableException()
        return root.map { element ->
            try {
                json.decodeFromJsonElement(ReferralDto.serializer(), element)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
