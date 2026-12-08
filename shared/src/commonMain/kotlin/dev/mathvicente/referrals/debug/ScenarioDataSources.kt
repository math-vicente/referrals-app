package dev.mathvicente.referrals.debug

import dev.mathvicente.referrals.data.ReferralsDataSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

/*
 * As fontes dos cenários de debug (system-design, Cenários de debug). Cada uma imita um comportamento da fonte:
 * vazia, com falha ou lenta. O `DebugScenario` escolhe qual usar.
 *
 * Regras:
 * - São pequenas e não conhecem o cenário.
 * - O repositório trata cada uma como trata o arquivo real: uma falha de leitura vira Erro (RN-21).
 */

/** A fonte do cenário Primeira vez: devolve a lista vazia (`[]`), sem ler o arquivo. Leva a Sem indicações (RN-21). */
internal class EmptyReferralsDataSource : ReferralsDataSource {
    override suspend fun read(): String = "[]"
}

/**
 * A fonte do cenário Erro e depois sucesso. Envolve o [delegate], que é a fonte real.
 *
 * Regras:
 * - Falha só na 1ª leitura desta instância. As outras leem o [delegate].
 * - Leva a Erro e, na nova tentativa, ao conteúdo.
 */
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

/**
 * A fonte do cenário Carregamento lento. Envolve o [delegate], que é a fonte real.
 * Toda leitura espera [latency], com `delay` de coroutine, e depois lê o [delegate]. Mantém o Carregando na tela.
 * Nos testes, o `delay` usa o tempo virtual, e o teste não espera de verdade.
 */
internal class DelayedReferralsDataSource(
    private val delegate: ReferralsDataSource,
    private val latency: Duration = 2.seconds,
) : ReferralsDataSource {
    override suspend fun read(): String {
        delay(latency)
        return delegate.read()
    }
}
