package dev.mathvicente.referrals.data

/**
 * A fonte bruta das indicações: o texto do `statements.json` (data-source.md).
 * Lança uma exceção se a leitura falhar. Os cenários de debug decoram esta interface.
 */
internal interface ReferralsDataSource {
    suspend fun read(): String
}
