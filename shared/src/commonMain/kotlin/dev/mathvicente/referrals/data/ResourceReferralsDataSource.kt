package dev.mathvicente.referrals.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import referrals.shared.generated.resources.Res

/** Lê o `statements.json` dos recursos do Compose, fora da thread principal (data-source.md). */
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
