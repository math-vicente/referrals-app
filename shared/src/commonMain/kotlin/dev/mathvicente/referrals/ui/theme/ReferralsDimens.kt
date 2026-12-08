package dev.mathvicente.referrals.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Os tokens de espaço, de canto e de tamanho da UI-001. São as únicas medidas das duas telas.
 * Leia por `ReferralsTheme.dimens` dentro de [ReferralsTheme]. Não use um `dp` fixo no componente.
 */
@Immutable
internal data class ReferralsDimens(
    val space: Space = Space(),
    val radius: Radius = Radius(),
    val size: Size = Size(),
) {
    @Immutable
    data class Space(
        val xs: Dp = 4.dp,
        val sm: Dp = 8.dp,
        val md: Dp = 12.dp,
        val lg: Dp = 16.dp,
        val xl: Dp = 24.dp,
    )

    @Immutable
    data class Radius(
        val card: Dp = 12.dp,
        val chip: Dp = 8.dp,
    )

    @Immutable
    data class Size(
        /** Alvo mínimo de toque: todo controle tocável tem pelo menos esta altura e largura (RF-26). */
        val touchMin: Dp = 48.dp,
        val icon: Dp = 24.dp,
        val iconSmall: Dp = 18.dp,
    )
}
