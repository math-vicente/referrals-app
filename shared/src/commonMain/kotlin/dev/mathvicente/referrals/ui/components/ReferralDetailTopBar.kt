package dev.mathvicente.referrals.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A barra do detalhe (UI-002, RF-30): a seta lida como "Voltar" e o [name] do cliente como heading.
 * Sem [name], a barra tem só a seta: o Carregando e o Não encontrado. O nome ausente chega já resolvido
 * ("Nome não informado") pelo `ReferralDetailContent`.
 */
@Composable
internal fun ReferralDetailTopBar(name: String?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    TopBar(title = name, onBack = onBack, modifier = modifier)
}
