package dev.mathvicente.referrals.ui.navigation

import kotlinx.serialization.Serializable

/** A Tela de Indicações dos Parceiros (system-design, Navegação). */
@Serializable
internal data object ReferralsRoute

/** O detalhe da indicação [id], com o olho da lista em [valuesHidden] (RF-34). */
@Serializable
internal data class ReferralDetailRoute(val id: String, val valuesHidden: Boolean)
