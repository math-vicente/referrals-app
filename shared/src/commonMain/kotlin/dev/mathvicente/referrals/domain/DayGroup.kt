package dev.mathvicente.referrals.domain

import kotlinx.datetime.LocalDate

/**
 * Um grupo do dia: as indicações de uma mesma data local. A lista mostra cada grupo sob um cabeçalho de data.
 * O `GroupReferralsByDayUseCase` cria os grupos a partir do recorte.
 *
 * Regras:
 * - As indicações já vêm ordenadas (RN-12).
 * - [isToday] marca o grupo "Hoje" (RN-13).
 */
internal data class DayGroup(
    val date: LocalDate,
    val isToday: Boolean,
    val referrals: List<Referral>,
)
