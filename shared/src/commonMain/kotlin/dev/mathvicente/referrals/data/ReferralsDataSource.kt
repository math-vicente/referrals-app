package dev.mathvicente.referrals.data

/**
 * A fonte bruta das indicações: o texto do `statements.json` (data-source.md). Separa o "de onde vem" do
 * "como interpretar". O repositório chama [read] a cada leitura e decodifica o texto.
 *
 * Regras:
 * - Lança uma exceção se a leitura falhar.
 * - Os cenários de debug decoram esta interface (padrão decorator): uma fonte do cenário recebe a fonte real
 *   e atrasa ou falha a leitura. A fonte vazia nem lê a real.
 */
internal interface ReferralsDataSource {
    suspend fun read(): String
}
