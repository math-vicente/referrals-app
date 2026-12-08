package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.day_header_today

/**
 * O cabeçalho do grupo do dia, acima das indicações daquele dia (RF-01, RN-13).
 * Serve para o parceiro ver em que dia cada indicação foi feita.
 * Passe o [dateText] e o [isToday] do `DayGroupUi`.
 *
 * Regras:
 * - [dateText] chega formatado pelo formatador nativo.
 * - O grupo de hoje começa com "Hoje".
 * - A caixa alta é só desenho: o leitor de tela lê o texto original, como heading (RF-22, CA-39).
 */
@Composable
internal fun DayHeader(dateText: String, isToday: Boolean, modifier: Modifier = Modifier) {
    val text = if (isToday) stringResource(Res.string.day_header_today, dateText) else dateText
    val dimens = ReferralsTheme.dimens
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.background)
            .clearAndSetSemantics {
                heading()
                contentDescription = text
            }
            .padding(start = dimens.space.lg, end = dimens.space.lg, top = dimens.space.lg, bottom = dimens.space.sm),
    ) {
        Text(
            text = text.uppercase(),
            style = ReferralsTheme.type.header,
            color = ReferralsTheme.colors.onSurfaceVariant,
        )
    }
}
