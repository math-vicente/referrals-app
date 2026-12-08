package dev.mathvicente.referrals.data

import kotlinx.serialization.json.Json

/**
 * A única instância do parser JSON da feature (data-source.md). O repositório usa por padrão para decodificar
 * o `statements.json`.
 *
 * Regras:
 * - Campos desconhecidos são ignorados: um campo novo no arquivo não quebra a leitura.
 */
internal val ReferralsJson: Json = Json { ignoreUnknownKeys = true }
