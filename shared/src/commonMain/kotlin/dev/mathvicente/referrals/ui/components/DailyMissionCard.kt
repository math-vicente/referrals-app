package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.ic_mission
import referrals.shared.generated.resources.mission_body
import referrals.shared.generated.resources.mission_title
import referrals.shared.generated.resources.share_my_link

/**
 * O cartão da missão do dia: convida o parceiro a compartilhar o link quando ainda não há indicação hoje
 * (RF-05, RN-17).
 * Serve para levar o parceiro a indicar no dia.
 * O `ReferralsContent` mostra o cartão quando `isDailyMissionVisible` é verdadeiro e passa [onShare], que
 * chama o compartilhamento do ViewModel.
 *
 * Regras:
 * - Fica abaixo do resumo, fora da lista.
 * - O título é heading.
 * - O botão tem foco próprio e alvo de 48 dp.
 * - O toque compartilha o link do parceiro (RN-20).
 */
@Composable
internal fun DailyMissionCard(onShare: () -> Unit, modifier: Modifier = Modifier) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.sm),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.accentContainer, RoundedCornerShape(dimens.radius.card))
            .padding(dimens.space.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimens.space.sm)) {
            Icon(
                painter = painterResource(Res.drawable.ic_mission),
                contentDescription = null,
                tint = colors.onAccentContainer,
                modifier = Modifier.size(dimens.size.icon),
            )
            Text(
                text = stringResource(Res.string.mission_title),
                style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
        }
        Text(text = stringResource(Res.string.mission_body), style = ReferralsTheme.type.body, color = colors.onSurface)
        Button(
            onClick = onShare,
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent),
            modifier = Modifier.fillMaxWidth().heightIn(min = dimens.size.touchMin),
        ) {
            Text(text = stringResource(Res.string.share_my_link), style = ReferralsTheme.type.body, textAlign = TextAlign.Center)
        }
    }
}
