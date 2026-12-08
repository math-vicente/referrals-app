package dev.mathvicente.referrals.data

import kotlinx.serialization.json.Json

/** A única instância do parser JSON da feature (data-source.md). Campos desconhecidos são ignorados. */
internal val ReferralsJson: Json = Json { ignoreUnknownKeys = true }
