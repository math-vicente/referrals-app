package dev.mathvicente.referrals.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A barra do topo do detalhe (UI-002, RF-30).
 * Serve para mostrar de quem é a indicação e para voltar à lista.
 * O `ReferralDetailContent` passa o [name] e o [onBack]. Usa a [TopBar] comum.
 *
 * Regras:
 * - A seta é lida como "Voltar", e o [name] do cliente é lido como heading.
 * - Sem [name], a barra tem só a seta: o Carregando e o Não encontrado.
 * - O nome ausente chega já resolvido ("Nome não informado") pelo `ReferralDetailContent`.
 */
@Composable
internal fun ReferralDetailTopBar(name: String?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    TopBar(title = name, onBack = onBack, modifier = modifier)
}
