package dev.mathvicente.referrals.ui.navigation

import kotlinx.serialization.Serializable

/** A rota da Tela de Indicações dos Parceiros, o destino inicial do [ReferralsNavHost] (system-design, Navegação). */
@Serializable
internal data object ReferralsRoute

/**
 * A rota do detalhe da indicação [id]. A lista navega para ela no toque num item.
 * [valuesHidden] leva o estado do olho (Ocultar valores) da lista, e o detalhe abre igual (RF-34).
 */
@Serializable
internal data class ReferralDetailRoute(val id: String, val valuesHidden: Boolean)
