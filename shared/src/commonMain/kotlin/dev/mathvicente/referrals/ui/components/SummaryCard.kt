package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import dev.mathvicente.referrals.presentation.referrals.SummaryUi
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.a11y_summary
import referrals.shared.generated.resources.summary_total

/**
 * O cartão do resumo, no topo da Tela de Indicações dos Parceiros. Mostra ao parceiro quantas indicações
 * do status do resumo há no recorte e quanto elas somam (RF-03).
 * Use com o [SummaryUi] que vem do `ReferralsUiState`, já calculado e formatado pelo ViewModel. Passe
 * [hidden] com o estado do olho (Ocultar valores) para mascarar o valor total.
 *
 * Regras:
 * - O rótulo da quantidade segue o status do resumo (RN-10).
 * - O leitor de tela lê o cartão como um só foco (um só nó).
 * - O cartão é uma live region educada. Quando um filtro muda, o leitor anuncia o novo resumo sem mover
 *   o foco (RF-24).
 * - Um traço vertical fino separa as duas colunas. Com a fonte a partir de 150%, elas empilham, uma embaixo da
 *   outra, e o traço some (RF-28).
 */
@Composable
internal fun SummaryCard(summary: SummaryUi, hidden: Boolean, modifier: Modifier = Modifier) {
    val countLabel = stringResource(summary.status.summaryCountLabel)
    val totalLabel = stringResource(Res.string.summary_total)
    val countText = summary.count.toString()
    val spoken = stringResource(
        Res.string.a11y_summary,
        countLabel,
        countText,
        totalLabel,
        moneySpokenText(summary.totalText, hidden),
    )
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    val stacked = LocalDensity.current.fontScale >= STACK_FONT_SCALE

    val count: @Composable (Modifier) -> Unit = { columnModifier ->
        Column(modifier = columnModifier, verticalArrangement = Arrangement.spacedBy(dimens.space.xs)) {
            Text(text = countLabel, style = ReferralsTheme.type.caption, color = colors.onSurfaceVariant)
            Text(text = countText, style = ReferralsTheme.type.amount, color = colors.onSurface)
        }
    }
    val total: @Composable (Modifier) -> Unit = { columnModifier ->
        Column(modifier = columnModifier, verticalArrangement = Arrangement.spacedBy(dimens.space.xs)) {
            Text(text = totalLabel, style = ReferralsTheme.type.caption, color = colors.onSurfaceVariant)
            MoneyText(
                text = summary.totalText,
                hidden = hidden,
                style = ReferralsTheme.type.amount,
                color = colors.accent,
            )
        }
    }

    val cardModifier = modifier
        .fillMaxWidth()
        .clearAndSetSemantics {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        }
        .border(1.dp, colors.skeleton, RoundedCornerShape(dimens.radius.card))
        .padding(dimens.space.lg)

    if (stacked) {
        Column(modifier = cardModifier, verticalArrangement = Arrangement.spacedBy(dimens.space.md)) {
            count(Modifier.fillMaxWidth())
            total(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = cardModifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(dimens.space.lg),
        ) {
            count(Modifier.weight(1f))
            VerticalDivider(thickness = 1.dp, color = colors.skeleton)
            total(Modifier.weight(1f))
        }
    }
}

/** A escala de fonte (1,5 = 150%) a partir da qual o resumo empilha as colunas (RF-28). */
private const val STACK_FONT_SCALE = 1.5f
