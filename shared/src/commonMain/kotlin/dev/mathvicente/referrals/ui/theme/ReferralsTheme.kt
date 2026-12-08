package dev.mathvicente.referrals.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalReferralsColors = staticCompositionLocalOf { ReferralsColors() }
private val LocalReferralsDimens = staticCompositionLocalOf { ReferralsDimens() }
private val LocalReferralsTypography = staticCompositionLocalOf { ReferralsTypography() }

/**
 * O tema das duas telas. Entrega as cores, as medidas e a tipografia da UI-001 a todo o conteúdo.
 * Envolva a raiz com ele, como fazem o `App`, o `DebugApp`, os previews e os testes de UI.
 *
 * Regras:
 * - Só claro (UI-001, Fora de escopo).
 * - Os componentes do Material leem os mesmos tokens, porque o `MaterialTheme` recebe as mesmas cores e estilos.
 */
@Composable
internal fun ReferralsTheme(content: @Composable () -> Unit) {
    val colors = ReferralsColors()
    val type = ReferralsTypography()
    CompositionLocalProvider(
        LocalReferralsColors provides colors,
        LocalReferralsDimens provides ReferralsDimens(),
        LocalReferralsTypography provides type,
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.accentContainer,
                onPrimaryContainer = colors.onAccentContainer,
                secondaryContainer = colors.accentContainer,
                onSecondaryContainer = colors.onAccentContainer,
                surface = colors.surface,
                onSurface = colors.onSurface,
                surfaceContainerLow = colors.surface,
                surfaceContainer = colors.surface,
                onSurfaceVariant = colors.onSurfaceVariant,
                background = colors.background,
                onBackground = colors.onSurface,
                outline = colors.outline,
                outlineVariant = colors.skeleton,
            ),
            typography = Typography(
                titleLarge = type.title,
                bodyLarge = type.body,
                bodyMedium = type.body,
                labelLarge = type.body,
                labelMedium = type.caption,
            ),
            content = content,
        )
    }
}

/**
 * O acesso aos tokens da UI-001 dentro de [ReferralsTheme]. Use `ReferralsTheme.colors`,
 * `ReferralsTheme.dimens` e `ReferralsTheme.type` num Composable.
 */
internal object ReferralsTheme {
    val colors: ReferralsColors
        @Composable @ReadOnlyComposable get() = LocalReferralsColors.current
    val dimens: ReferralsDimens
        @Composable @ReadOnlyComposable get() = LocalReferralsDimens.current
    val type: ReferralsTypography
        @Composable @ReadOnlyComposable get() = LocalReferralsTypography.current
}
