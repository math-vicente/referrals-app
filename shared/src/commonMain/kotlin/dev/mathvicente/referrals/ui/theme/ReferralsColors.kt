package dev.mathvicente.referrals.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Os tokens de cor da UI-001, só em tema claro. São as únicas cores das duas telas.
 * Leia por `ReferralsTheme.colors` dentro de [ReferralsTheme]. Não use uma cor fixa no componente.
 *
 * Regras:
 * - Os valores são provisórios até o layout de referência entrar no repositório.
 * - Cada par de texto foi conferido por contraste: texto ≥ 4,5:1, bordas e ícones ≥ 3:1 (RF-26).
 *   O número no KDoc de cada cor é esse contraste.
 */
@Immutable
internal data class ReferralsColors(
    /** Chip ativo, valor total, botões principais. #00875A no branco: 4,55:1. */
    val accent: Color = Color(0xFF00875A),
    val onAccent: Color = Color(0xFFFFFFFF),
    /** Fundo do chip ativo. Com [onAccentContainer]: 5,07:1. */
    val accentContainer: Color = Color(0xFFE3F5EC),
    val onAccentContainer: Color = Color(0xFF00754E),
    /** Área branca: barra, filtros, resumo e missão. */
    val surface: Color = Color(0xFFFFFFFF),
    /** Área cinza: a lista. */
    val background: Color = Color(0xFFF2F3F5),
    /** Texto principal: 16,5:1 no branco. */
    val onSurface: Color = Color(0xFF1D1F23),
    /** Texto secundário (produto, canal, rótulos): 6,2:1 no branco e 5,6:1 no cinza. */
    val onSurfaceVariant: Color = Color(0xFF5B616E),
    /** Bordas dos controles: 3,2:1 no branco. */
    val outline: Color = Color(0xFF8A909C),
    /** Blocos do Carregando. */
    val skeleton: Color = Color(0xFFE4E6EA),
    val status: StatusColors = StatusColors(),
)

/**
 * As cores de cada tag de status: fundo e texto. Leia por `ReferralsTheme.colors.status`.
 * O texto tem ≥ 4,5:1 com o fundo da tag. O número no KDoc de cada par é esse contraste.
 */
@Immutable
internal data class StatusColors(
    /** Verde: 6,2:1. */
    val valid: TagColors = TagColors(container = Color(0xFFE3F5EC), content = Color(0xFF00663F)),
    /** Cinza: 7,4:1. */
    val pending: TagColors = TagColors(container = Color(0xFFECEDF0), content = Color(0xFF474C55)),
    /** Laranja: 6,2:1. */
    val review: TagColors = TagColors(container = Color(0xFFFFEFD9), content = Color(0xFF8F4400)),
    /** Vermelho, de Estornada e Inválida: 5,6:1. */
    val negative: TagColors = TagColors(container = Color(0xFFFDE8E8), content = Color(0xFFB3261E)),
    /** Neutro, de Em atualização: 5,6:1. */
    val unknown: TagColors = TagColors(container = Color(0xFFF2F3F5), content = Color(0xFF5B616E)),
)

@Immutable
internal data class TagColors(val container: Color, val content: Color)
