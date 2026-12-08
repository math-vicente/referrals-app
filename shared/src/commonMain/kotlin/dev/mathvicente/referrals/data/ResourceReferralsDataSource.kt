package dev.mathvicente.referrals.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import referrals.shared.generated.resources.Res

/**
 * A fonte real: lê o `statements.json` dos recursos do Compose (data-source.md). É a fonte do release e a base
 * dos cenários de debug. O `AppContainer` usa por padrão.
 *
 * Regras:
 * - Lê fora da thread principal, no [dispatcher] (`Dispatchers.IO` por padrão).
 */
internal class ResourceReferralsDataSource(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ReferralsDataSource {

    override suspend fun read(): String = withContext(dispatcher) {
        Res.readBytes(STATEMENTS_PATH).decodeToString()
    }

    private companion object {
        const val STATEMENTS_PATH = "files/statements.json"
    }
}
