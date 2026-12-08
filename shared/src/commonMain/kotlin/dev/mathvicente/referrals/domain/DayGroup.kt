package dev.mathvicente.referrals.domain

import kotlinx.datetime.LocalDate

/** As indicações de um dia local, já ordenadas (RN-12). [isToday] marca o grupo "Hoje" (RN-13). */
internal data class DayGroup(
    val date: LocalDate,
    val isToday: Boolean,
    val referrals: List<Referral>,
)
