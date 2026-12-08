package dev.mathvicente.referrals.ui.navigation

import kotlinx.serialization.Serializable

/** A Tela de Indicações dos Parceiros (system-design, Navegação). */
@Serializable
data object ReferralsRoute

/** O detalhe da indicação [id], com o olho da lista em [valuesHidden] (RF-34). */
@Serializable
data class ReferralDetailRoute(val id: String, val valuesHidden: Boolean)
