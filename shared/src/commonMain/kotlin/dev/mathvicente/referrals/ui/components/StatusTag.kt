package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import dev.mathvicente.referrals.domain.ReferralStatus
import dev.mathvicente.referrals.ui.theme.ReferralsTheme
import dev.mathvicente.referrals.ui.theme.TagColors
import org.jetbrains.compose.resources.stringResource

/**
 * A tag colorida com o status da indicação, comum às duas telas (UI-001).
 * Serve para o parceiro ver o status de relance.
 * Passe o [status]: o rótulo e as cores saem dele.
 *
 * Regras:
 * - O rótulo fica sempre visível: o status nunca depende só da cor (RF-27, CA-41).
 */
@Composable
internal fun StatusTag(status: ReferralStatus, modifier: Modifier = Modifier) {
    val colors = status.tagColors()
    val dimens = ReferralsTheme.dimens
    Text(
        text = stringResource(status.label),
        style = ReferralsTheme.type.caption.copy(fontWeight = FontWeight.SemiBold),
        color = colors.content,
        modifier = modifier
            .background(colors.container, RoundedCornerShape(dimens.radius.chip))
            .padding(horizontal = dimens.space.sm, vertical = dimens.space.xs),
    )
}

@Composable
private fun ReferralStatus.tagColors(): TagColors {
    val status = ReferralsTheme.colors.status
    return when (this) {
        ReferralStatus.VALID -> status.valid
        ReferralStatus.PENDING -> status.pending
        ReferralStatus.IN_REVIEW -> status.review
        ReferralStatus.REVERSED, ReferralStatus.INVALID -> status.negative
        ReferralStatus.UNKNOWN -> status.unknown
    }
}
