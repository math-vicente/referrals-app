package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_detail_row

/**
 * Uma linha de informação do detalhe, como o produto ou o canal (UI-002).
 * Serve para mostrar um par rótulo e valor.
 * Passe o [label] e o [value] já prontos: o [label] fica à esquerda, e o [value] à direita.
 *
 * Regras:
 * - Quando os dois não cabem lado a lado, como com a fonte em 200%, o valor desce para baixo do rótulo, e
 *   nada é cortado (RF-28).
 * - Para o leitor de tela, a linha é um só foco: "{rótulo}, {valor}".
 */
@Composable
internal fun DetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    val spoken = stringResource(Res.string.a11y_detail_row, label, value)
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    FlowRow(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(dimens.space.xs),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.size.touchMin)
            .clearAndSetSemantics { contentDescription = spoken }
            .padding(vertical = dimens.space.md),
    ) {
        Text(
            text = label,
            style = ReferralsTheme.type.body,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(end = dimens.space.lg),
        )
        Text(
            text = value,
            style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
        )
    }
}
