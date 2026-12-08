package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.back
import referrals.shared.generated.resources.ic_back

/**
 * A barra da tela (UI-001): o título como heading (RF-22, CA-39). A seta "Voltar" aparece só quando o host
 * fornece um destino, por [onBack]; sem destino, a tela é a raiz.
 */
@Composable
internal fun ReferralsTopBar(title: String, onBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    TopBar(title = title, onBack = onBack, modifier = modifier)
}

/**
 * A barra comum às duas telas: a seta "Voltar" (com [onBack]) e o [title] centralizado, como heading.
 * Sem [title], a barra tem só a seta (o Carregando do detalhe, UI-002).
 */
@Composable
internal fun TopBar(title: String?, onBack: (() -> Unit)?, modifier: Modifier = Modifier) {
    val dimens = ReferralsTheme.dimens
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ReferralsTheme.colors.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .heightIn(min = dimens.size.touchMin + dimens.space.sm)
            .padding(horizontal = dimens.space.xs),
    ) {
        if (onBack != null) {
            TouchIconButton(
                description = stringResource(Res.string.back),
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Icon(painterResource(Res.drawable.ic_back), contentDescription = null, tint = ReferralsTheme.colors.onSurface)
            }
        }
        if (title != null) {
            Text(
                text = title,
                style = ReferralsTheme.type.title,
                color = ReferralsTheme.colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = dimens.size.touchMin)
                    .semantics { heading() },
            )
        }
    }
}
