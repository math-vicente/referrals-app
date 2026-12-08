package dev.mathvicente.referrals.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

/**
 * Um botão só de ícone, como a seta, o funil e o olho.
 * Serve para garantir o alvo de toque mínimo e a leitura certa em todo botão de ícone.
 * Passe o [description], o [onClick] e o ícone em [content], com `contentDescription = null`.
 *
 * Regras:
 * - O alvo de toque é de 48 × 48 dp (RF-26).
 * - O [description] é o que o leitor de tela lê, e o ícone dentro dele é decorativo.
 */
@Composable
internal fun TouchIconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(ReferralsTheme.dimens.size.touchMin)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        content = content,
    )
}
