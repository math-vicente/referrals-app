package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.ReferralsDataSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

/*
 * As fontes dos cenários de debug (system-design, Cenários de debug). São pequenas e não conhecem o cenário.
 * O repositório trata cada uma como trata o arquivo real: uma falha de leitura vira Erro (RN-21).
 */

/** A lista vazia (`[]`), sem ler o arquivo: leva a Sem indicações (RN-21). */
internal class EmptyReferralsDataSource : ReferralsDataSource {
    override suspend fun read(): String = "[]"
}

/** Falha só na 1ª leitura desta instância; as outras leem o [delegate]. Leva a Erro e, na nova tentativa, ao conteúdo. */
internal class FailOnceReferralsDataSource(private val delegate: ReferralsDataSource) : ReferralsDataSource {
    private var hasFailed = false

    override suspend fun read(): String {
        if (!hasFailed) {
            hasFailed = true
            throw IllegalStateException("Simulated debug scenario failure")
        }
        return delegate.read()
    }
}

/** Toda leitura espera [latency], com `delay` de coroutine, e depois lê o [delegate]. Mantém o Carregando na tela. */
internal class DelayedReferralsDataSource(
    private val delegate: ReferralsDataSource,
    private val latency: Duration = 2.seconds,
) : ReferralsDataSource {
    override suspend fun read(): String {
        delay(latency)
        return delegate.read()
    }
}
