package dev.mathvicente.referrals.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Os tokens de tipografia da UI-001. São os únicos estilos de texto das duas telas.
 * Leia por `ReferralsTheme.type` dentro de [ReferralsTheme].
 *
 * Regras:
 * - Os tamanhos são em `sp`: seguem a fonte do sistema (RF-28).
 */
@Immutable
internal data class ReferralsTypography(
    val title: TextStyle = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    val amount: TextStyle = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    val body: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    val caption: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    val header: TextStyle = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
    ),
    /** O rótulo da tag de status no item da lista, menor que o `caption` do detalhe. */
    val tag: TextStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
)
