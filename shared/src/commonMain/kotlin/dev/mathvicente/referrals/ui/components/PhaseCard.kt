package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import org.jetbrains.compose.resources.stringResource
import referrals.shared.generated.resources.Res
import referrals.shared.generated.resources.phase_title

/**
 * O bloco "O que eu preciso fazer?" do detalhe (RF-32, UI-002).
 * Serve para explicar ao parceiro o que o status significa e o que ele pode fazer.
 * Passe o [text] da fase, lido do `strings.xml` a partir da `ReferralGuidance`.
 *
 * Regras:
 * - O título é heading.
 * - O [text] da fase (RN-18) é lido em seguida, como um nó próprio: um foco separado do título.
 */
@Composable
internal fun PhaseCard(text: String, modifier: Modifier = Modifier) {
    val colors = ReferralsTheme.colors
    val dimens = ReferralsTheme.dimens
    Column(
        verticalArrangement = Arrangement.spacedBy(dimens.space.sm),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background, RoundedCornerShape(dimens.radius.card))
            .padding(dimens.space.lg),
    ) {
        Text(
            text = stringResource(Res.string.phase_title),
            style = ReferralsTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = text, style = ReferralsTheme.type.body, color = colors.onSurface)
    }
}
